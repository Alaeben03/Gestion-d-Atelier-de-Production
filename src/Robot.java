package src ;

import jade.core.*;
import jade.lang.acl.*;
import java.util.*;
import jade.core.behaviours.*;
import jade.domain.DFService;
import jade.domain.FIPAException;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;
import java.io.IOException;


public class Robot extends Agent {

    private HashMap<String, Double> competences;  // Compétences du robot (nom, niveau)
    private Queue<Produit> fileAttente;          // File d'attente des produits
    private boolean enTraitement;                // État du robot (disponible ou non)
    private double lambda3;                      // Temps de traitement des produits
    private String localName;

    // Constructeur
    public Robot() {
        this.competences = new HashMap<>();
        this.fileAttente = new LinkedList<>();
        this.enTraitement = false;
        this.lambda3 = 0.0;
        this.localName = null;
    }

    public void setLocalName(String localName) {
        this.localName = localName;
    }
    
    public String getRobotName() {
        return this.localName;
    }
    
    // Getter pour lambda3
    public double getLambda3() {
        return lambda3;
    }

    // Setter pour lambda3
    public void setLambda3(double lambda3) {
        this.lambda3 = lambda3;
    }

    // Méthodes pour gérer les compétences
    public void ajouterCompetences(List<String> competencesListe) {
        Random random = new Random();
        for (String competence : competencesListe) {
            double niveau = 0.2 + (0.8 * random.nextDouble()); // Génère un niveau entre 0.2 et 1 (non inclus)
            competences.put(competence, niveau);
        }
    }

    public double getNiveauCompetence(String competence) {
        return competences.getOrDefault(competence, 0.0);
    }

    public boolean aCompetence(String competence) {
        return competences.containsKey(competence);
    }

    // Méthodes pour gérer la file d'attente
    public void ajouterProduitDansFile(Produit produit) {
        fileAttente.add(produit);
    }

    public Produit prochainProduit() {
        return fileAttente.poll();  // Retire et renvoie le produit en tête de file
    }

    public boolean fileVide() {
        return fileAttente.isEmpty();
    }

    // Gestion de l'état du robot
    public boolean estDisponible() {
        return !enTraitement;
    }

    public void setEnTraitement(boolean enTraitement) {
        this.enTraitement = enTraitement;
    }

    // Nouvelle méthode : traiter un produit
    public Produit traiterProduit() {
        if (!fileVide() && estDisponible()) {
            Produit produit = prochainProduit();
            setEnTraitement(true);
            for (String competence : produit.getCompetencesRequises().keySet()) {
                if (aCompetence(competence)) {
                    boolean reussi = false;
                    for (int tentatives = 0; tentatives < 3 && !reussi; tentatives++) {
                        double niveau = getNiveauCompetence(competence);
                        if (Math.random() < niveau) {
                            produit.terminerCompetence(competence);
                            reussi = true;
                        }
                    }
                }
            }
            setEnTraitement(false);
            return produit;
        }
        return null;
    }

    // Nouvelle méthode : recevoir un produit d'un autre agent (Atelier)
    public void recevoirProduit(ACLMessage message) {
        try {
            Produit produit = (Produit) message.getContentObject();
            System.out.println("Produit reçu : ID " + produit.getId() + " de " + message.getSender().getLocalName());
            ajouterProduitDansFile(produit);
        } catch (Exception e) {
            System.out.println("Erreur lors de la réception du produit: " + e.getMessage());
        }
    }

    // Nouvelle méthode : envoyer un produit à l'agent Atelier
    public void envoyerProduitAAtelier(Produit produit, String atelierAID) {
        ACLMessage message = new ACLMessage(ACLMessage.INFORM);
        message.addReceiver(new AID(atelierAID, AID.ISLOCALNAME)); // Ajouter le destinataire
        message.setOntology("Produit-Transfer"); // Définir l'ontologie pour filtrage
    
        try {
            // Sérialiser l'objet Produit
            message.setContentObject(produit);
            send(message); // Envoyer le message
            System.out.println("Produit envoyé à l'atelier : ID " + produit.getId() + ", Atelier : " + atelierAID);
        } catch (IOException e) {
            System.err.println("Erreur lors de la sérialisation du produit : " + e.getMessage());
            e.printStackTrace();
        }
    }
    

    @Override
    protected void setup() {
    System.out.println("Robot agent " + getLocalName() + " prêt.");

    // Initialisation des compétences depuis les arguments
    Object[] args = getArguments();
    competences = new HashMap<>();
    if (args != null && args.length > 0) {
        String[] competenceArray = args[0].toString().split("-");
        for (String competence : competenceArray) {
            competences.put(competence, 0.1 + Math.random() * 0.9); // Niveau aléatoire entre 0.1 et 1.0
        }
    }

    // Enregistrer chaque compétence comme un service unique
    try {
        DFAgentDescription dfd = new DFAgentDescription();
        dfd.setName(getAID());
        for (String competence : competences.keySet()) {
            ServiceDescription sd = new ServiceDescription();
            sd.setType("robot-service");
            sd.setName(competence); // Enregistrer la compétence comme service
            dfd.addServices(sd);
        }
        DFService.register(this, dfd);
        System.out.println("Robot " + getLocalName() + " enregistré avec compétences : " + competences.keySet());
    } catch (FIPAException e) {
        System.err.println("Erreur lors de l'enregistrement des compétences : " + e.getMessage());
    }
    // Comportement pour recevoir les produits
    addBehaviour(new CyclicBehaviour() {
        @Override
        public void action() {
            MessageTemplate template = MessageTemplate.MatchOntology("Produit-Transfer");
            ACLMessage message = receive(template);

            if (message != null) {
                System.out.println("Message reçu par le robot : " + getLocalName());
                try {
                    Produit produit = (Produit) message.getContentObject();
                    System.out.println("Produit reçu : " + produit.getNom() + ", compétences restantes : " + produit.getCompetencesRequises());
                    recevoirProduit(message);
                    Produit produitTraite = traiterProduit();
                    if (produitTraite != null) {
                        envoyerProduitAAtelier(produitTraite, message.getSender().getLocalName());
                    }
                } catch (UnreadableException e) {
                    System.err.println("Erreur lors de la désérialisation du produit : " + e.getMessage());
                }
            } else {
                block(); // Attendre un message
            }
        }
    });
}

}

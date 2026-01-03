package src;

import jade.core.*;
import jade.core.behaviours.*;
import jade.domain.DFService;
import jade.domain.FIPAException;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;
import jade.lang.acl.*;

import java.io.IOException;
import java.util.*;


public class Atelier extends Agent {

    private HashMap<String, Robot> competenceToRobot;  // Associe chaque compétence à un robot
    private Queue<Produit> produitsEnTraitement;       // File des produits en cours de traitement
    private Queue<Produit> produitsFini;              // File des produits finis
    private int lambda1;                              // Paramètre lambda1
    private int lambda2;                              // Paramètre lambda2
    private int lambda3;                              // Paramètre lambda3
    private int nombreDeCompetences;                 // Nombre de compétences nécessaires
    private int nombreDeProduits;                    // Nombre total de produits
    private List<Robot> listeDesRobots;              // Liste des robots pour communication

    // Constructeur
    public Atelier() {
        this.competenceToRobot = new HashMap<>();
        this.produitsEnTraitement = new LinkedList<>();
        this.produitsFini = new LinkedList<>();
        this.lambda1 = 0;
        this.lambda2 = 0;
        this.lambda3 = 0;
        this.nombreDeCompetences = 0;
        this.nombreDeProduits = 0;
        this.listeDesRobots = new ArrayList<>();
    }

    // Getters et Setters
    public int getLambda1() {
        return lambda1;
    }

    public void setLambda1(int lambda1) {
        this.lambda1 = lambda1;
    }

    public int getLambda2() {
        return lambda2;
    }

    public void setLambda2(int lambda2) {
        this.lambda2 = lambda2;
    }

    public int getLambda3() {
        return lambda3;
    }

    public void setLambda3(int lambda3) {
        this.lambda3 = lambda3;
    }

    public int getNombreDeCompetences() {
        return nombreDeCompetences;
    }

    public void setNombreDeCompetences(int nombreDeCompetences) {
        this.nombreDeCompetences = nombreDeCompetences;
    }

    public int getNombreDeProduits() {
        return nombreDeProduits;
    }

    public void setNombreDeProduits(int nombreDeProduits) {
        this.nombreDeProduits = nombreDeProduits;
    }

    public List<Robot> getListeDesRobots() {
        return listeDesRobots;
    }

    public void ajouterRobot(Robot robot) {
        this.listeDesRobots.add(robot);
    }

    public HashMap<String, Robot> getCompetenceToRobot() {
        return competenceToRobot;
    }

    public void associerCompetenceRobot(String competence, Robot robot) {
        this.competenceToRobot.put(competence, robot);
    }

    public Queue<Produit> getProduitsEnTraitement() {
        return produitsEnTraitement;
    }

    public Queue<Produit> getProduitsFini() {
        return produitsFini;
    }

    public void ajouterProduitEnTraitement(Produit produit) {
        this.produitsEnTraitement.add(produit);
    }

    public void ajouterProduitFini(Produit produit) {
        this.produitsFini.add(produit);
    }

    // Méthode : Initialiser un robot avec son nom et ses compétences
    public void initialiserRobot(String nomRobot, List<String> competences) {
        // Construire une chaîne de compétences à partir de la liste
        StringBuilder competencesBuilder = new StringBuilder();
        for (int i = 0; i < competences.size(); i++) {
            if (i > 0) competencesBuilder.append("-");
            competencesBuilder.append(competences.get(i));
        }
        String competencesString = competencesBuilder.toString();
    
        try {
            // Créer dynamiquement un nouvel agent robot
            getContainerController().createNewAgent(nomRobot, "src.Robot", new Object[]{competencesString}).start();
            System.out.println("Robot créé : " + nomRobot + " avec compétences : " + competences);
        } catch (Exception e) {
            System.err.println("Erreur lors de la création du robot : " + e.getMessage());
        }
    }
    

    // Méthode : Initialiser un produit et l'ajouter en traitement
    public void initialiserProduit(String nomProduit, int quantite, List<String> competences) {
        for (int i = 0; i < quantite; i++) {
            Produit produit = new Produit(i + 1); // Passer un ID unique
            produit.setNom(nomProduit);
            produit.setCompetencesRequises(competences);
            ajouterProduitEnTraitement(produit);
        }
        System.out.println("Produit " + nomProduit + " initialisé avec quantité: " + quantite + ", compétences: " + competences);
    }

    // Méthode : Envoyer un produit à un robot
    public void envoyerProduitARobot() {
        Produit produit = produitsEnTraitement.poll();
        if (produit != null) {
            for (String competence : produit.getCompetencesRequises().keySet()) {
                if (!produit.isCompetenceTerminee(competence)) {
                    AID robotAID = rechercherRobot(competence);
                    if (robotAID != null) {
                        ACLMessage message = new ACLMessage(ACLMessage.REQUEST);
                        message.addReceiver(robotAID);
                        message.setOntology("Produit-Transfer");
                        try {
                            message.setContentObject(produit);
                            System.out.println("Produit envoyé au robot " + robotAID.getLocalName() + " pour compétence : " + competence);
                            send(message);
                            return;
                        } catch (IOException e) {
                            System.err.println("Erreur lors de la sérialisation du produit : " + e.getMessage());
                        }
                    }
                }
            }
            System.out.println("Aucun robot disponible pour traiter les compétences restantes du produit.");
        } else {
            System.out.println("Aucun produit en traitement à envoyer.");
        }
    }
    
    // Méthode : Traiter un produit reçu d'un robot
    public void traiterProduitRecu(Produit produit) {
        if (produit.estTermine()) {
            ajouterProduitFini(produit);
            System.out.println("Produit terminé et ajouté à la file des produits finis : " + produit.getNom());
        } else {
            ajouterProduitEnTraitement(produit);
            System.out.println("Produit incomplet, réajouté à la file des produits en traitement : " + produit.getNom());
        }
    }
    

    // Méthode : Afficher les produits finis
    public void afficherProduitsFini() {
        System.out.println("Liste des produits finis :");
        for (Produit produit : produitsFini) {
            System.out.println("- " + produit.getNom());
        }
    }

    
    @Override
    protected void setup() {
    System.out.println("Atelier agent " + getLocalName() + " prêt.");

    // Enregistrer l'atelier auprès des pages jaunes
    DFAgentDescription dfd = new DFAgentDescription();
    dfd.setName(getAID());
    ServiceDescription sd = new ServiceDescription();
    sd.setType("atelier-service");
    sd.setName("atelier");
    dfd.addServices(sd);

    try {
        DFService.register(this, dfd);
        System.out.println("Service enregistré auprès des pages jaunes : " + sd.getName());
    } catch (FIPAException e) {
        System.err.println("Erreur lors de l'enregistrement auprès des pages jaunes : " + e.getMessage());
    }

    // Initialisation des produits et robots via les arguments
    Object[] args = getArguments();
    if (args != null && args.length > 0) {
        System.out.println("Traitement des arguments pour initialisation...");
        String[] parsedArgs = Arrays.stream(args).map(Object::toString).toArray(String[]::new);
        traiterArguments(parsedArgs);
        System.out.println("Initialisation terminée.");
    } else {
        System.out.println("Aucun argument fourni pour l'initialisation.");
    }
    System.out.println(this.getListeDesRobots());
    // Comportement pour envoyer les produits à intervalles aléatoires entre lambda1 et lambda2
    addBehaviour(new CyclicBehaviour() {
        @Override
        public void action() {
            if (!produitsEnTraitement.isEmpty()) {
                try {
                    // Génération d'un délai aléatoire entre lambda1 et lambda2
                    long delay = (long) ((lambda1 + (Math.random() * (lambda2 - lambda1))) * 1000);
                    System.out.println("Envoi du prochain produit après " + delay + " ms...");
                    Thread.sleep(delay); // Introduit le délai
    
                    // Envoi du produit
                    envoyerProduitARobot();
                } catch (InterruptedException e) {
                    System.err.println("Erreur dans le délai : " + e.getMessage());
                }
            } else {
                block(); // Bloque si aucun produit n'est en traitement
            }
        }
    });
    
    // Comportement pour recevoir les produits traités par les robots
    addBehaviour(new CyclicBehaviour() {
        @Override
        public void action() {
            // Filtrer les messages par ontologie "Produit-Transfer"
            MessageTemplate template = MessageTemplate.MatchOntology("Produit-Transfer");
            ACLMessage message = receive(template);
    
            if (message != null) {
                try {
                    // Désérialisation du produit envoyé par le robot
                    Produit produit = (Produit) message.getContentObject();
                    System.out.println("Produit reçu de " + message.getSender().getLocalName() + " : " + produit.getNom());
    
                    // Traiter le produit reçu
                    traiterProduitRecu(produit);
    
                    // Vérification si tous les produits sont terminés
                    if (produitsFini.size() == nombreDeProduits) {
                        afficherProduitsFini();
                        doDelete(); // Terminer l'agent après affichage
                    }
                } catch (UnreadableException e) {
                    System.err.println("Erreur lors de la réception du produit : " + e.getMessage());
                }
            } else {
                block(); // Bloque si aucun message n'est reçu
            }
        }
    });
    
}
  
    private AID rechercherRobot(String competence) {
        DFAgentDescription template = new DFAgentDescription();
        ServiceDescription sd = new ServiceDescription();
        sd.setType("robot-service");
        sd.setName(competence); // Chercher des robots pour une compétence spécifique
        template.addServices(sd);

        try {
            DFAgentDescription[] result = DFService.search(this, template);
            if (result.length > 0) {
                System.out.println("Robot trouvé pour la compétence " + competence + " : " + result[0].getName().getLocalName());
                return result[0].getName();
            }
        } catch (FIPAException e) {
            System.err.println("Erreur lors de la recherche des robots dans les Pages Jaunes : " + e.getMessage());
        }
        System.out.println("Aucun robot trouvé pour la compétence : " + competence);
        return null;
    }

    // Méthode : Traiter les arguments
    public void traiterArguments(String[] args) {
        for (String arg : args) {
            if (arg.startsWith("lambda1=")) {
                setLambda1(Integer.parseInt(arg.split("=")[1]));
            } else if (arg.startsWith("lambda2=")) {
                setLambda2(Integer.parseInt(arg.split("=")[1]));
            } else if (arg.startsWith("lambda3=")) {
                setLambda3(Integer.parseInt(arg.split("=")[1]));
            } else if (arg.startsWith("n_competence=")) {
                setNombreDeCompetences(Integer.parseInt(arg.split("=")[1]));
            } else if (arg.startsWith("product=(")) {
                String[] parts = arg.substring(9, arg.length() - 1).split(" ");
                String nomProduit = parts[0];
                int quantite = Integer.parseInt(parts[1]);
                List<String> competences = Arrays.asList(Arrays.copyOfRange(parts, 2, parts.length));
                initialiserProduit(nomProduit, quantite, competences);
                setNombreDeProduits(getNombreDeProduits() + quantite);
            } else if (arg.startsWith("robot=(")) {
                String[] parts = arg.substring(7, arg.length() - 1).split(" ");
                String nomRobot = parts[0];
                List<String> competences = Arrays.asList(Arrays.copyOfRange(parts, 1, parts.length));
                initialiserRobot(nomRobot, competences);
            }
        }
    }
}

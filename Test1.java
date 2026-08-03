import java.util.ArrayList;
import java.util.List;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
 interface Vaccinable{
    boolean estVaccine();
    void vacciner();}
abstract class Animal implements Vaccinable {
    protected String id;
    protected double poids;
    protected int age;
    protected boolean vaccine=false;
    public Animal(String id,double poids,int age){
        this.id=id;
        this.poids=poids;
        this.age=age;
    }
    public abstract String crier();
    public abstract double productionJournaliere();
    @Override
    public boolean estVaccine(){
        return vaccine;
    }

 @Override
    public void vacciner(){
        vaccine=true;
    }
    public void afficher(){
        System.out.println("Identifiant:"+id);
         System.out.println("Type de cris:"+crier());
          System.out.println("Production journaliere:"+productionJournaliere());
          if(vaccine==true){ System.out.println("L'animal est vacciné");}
          else { System.out.println("L'animal n'est pas vacciné");}
    }
}
class Vache extends Animal{
    private double litresParjour;
    public Vache(String id,double poids,int age,double litres){
        super( id,poids,age);
        this.litresParjour=litres;
    }
    @Override
    public String crier(){
        return "Meuh";
    }
    @Override
    public double productionJournaliere(){
        return litresParjour;
    }
}

class Poule extends Animal{
    private double oeufsParjour;
    public Poule(String id,double poids,int age,int oeufs){
        super( id,poids,age);
        this.oeufsParjour=oeufs;
    }
    @Override
    public String crier(){
        return "cot cot";
    }
    @Override
    public double productionJournaliere(){
        return oeufsParjour; 
    }

}
class Mouton extends Animal{
    private double laineParjour;
    public Mouton(String id,double poids,int age,double laineParjour){
        super( id,poids,age);
        this.laineParjour=laineParjour;
    }
    @Override
    public String crier(){
        return "Béééé";
    }
    @Override
    public double productionJournaliere(){
        return laineParjour; 
    }

}
class Elevage{
    private List<Animal> animaux=new ArrayList<>();
    public void ajouter(Animal a){
        animaux.add(a);}
public double productionTotale(){
    double totale=0;
    for(int i=0;i<animaux.size();i++){
    Animal a =animaux.get(i);
        totale=totale+a.productionJournaliere();
    }
    return totale;
}
public void listerNonVaccines(){
    for(Animal a:animaux){
        if(a.estVaccine()==false){
            a.afficher();
    }
}
}
public void vaccinerTous(){
    for(Animal a:animaux){
            a.vacciner();
    }
}
public void afficherTous(){
    for(Animal a:animaux){
            a.afficher();
    }
}
}
class ConnexionBD {
    // Adapte l'utilisateur et le mot de passe a ta configuration MySQL
    private static final String URL = "jdbc:mysql://localhost:3306/cheptel";
    private static final String UTILISATEUR = "root";
    private static final String MOT_DE_PASSE = "TON_MOT_DE_PASSE";

    public static Connection getConnexion() throws SQLException {
        return DriverManager.getConnection(URL, UTILISATEUR, MOT_DE_PASSE);
    }
}
class AnimalDAO {

    // Enregistre un animal dans la base
    public void ajouter(Animal a) {
        String sql = "INSERT INTO animaux (id, type, poids, age, production, vaccine) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, a.id);
            stmt.setString(2, a.getClass().getSimpleName());
            stmt.setDouble(3, a.poids);
            stmt.setInt(4, a.age);
            stmt.setDouble(5, a.productionJournaliere());
            stmt.setBoolean(6, a.estVaccine());

            stmt.executeUpdate();
            System.out.println("Animal " + a.id + " ajoute en base.");

        } catch (SQLException e) {
            System.out.println("Erreur lors de l'ajout : " + e.getMessage());
        }
    }

    // Affiche tous les animaux enregistres en base
    public void afficherTous() {
        String sql = "SELECT * FROM animaux";

        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                System.out.println(
                    rs.getString("id") + " | " +
                    rs.getString("type") + " | " +
                    "poids=" + rs.getDouble("poids") + " | " +
                    "age=" + rs.getInt("age") + " | " +
                    "prod=" + rs.getDouble("production") + " | " +
                    "vaccine=" + rs.getBoolean("vaccine")
                );
            }

        } catch (SQLException e) {
            System.out.println("Erreur lors de la lecture : " + e.getMessage());
        }
    }
 // Met a jour le statut vaccinal d'un animal
    public void vacciner(String id) {
        String sql = "UPDATE animaux SET vaccine = TRUE WHERE id = ?";

        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Erreur lors de la vaccination : " + e.getMessage());
        }
    }
}


public class Test1{
    public static void main(String[] args){
        AnimalDAO dao = new AnimalDAO(); 
    Elevage elevage=new Elevage();
        Animal v1=new Vache("A1",550.0,36,18.5);
        Animal v2=new Vache("A2",700.0,24,15.5);
        Animal p1=new Poule("B1",3.0,8,15);
        Animal p2=new Poule("B2",2.5,6,9);
        Animal m1=new Mouton("C1",60.0,18,120.0);
        Animal[] animaux={v1,v2,p1,p2,m1};
        for(int i=0;i<animaux.length;i++){
            dao.ajouter(animaux[i]);
            elevage.ajouter(animaux[i]);
        }
        dao.vacciner("A1");
        dao.vacciner("B1");
        dao.afficherTous();
        System.out.println("La production totale est:"+ elevage.productionTotale());
        elevage.productionTotale();
        System.out.println("Les non vaccinés sont:");
        elevage.listerNonVaccines();
        elevage.vaccinerTous();
        System.out.println("Les non vaccinés apres:");
        elevage.listerNonVaccines();
    }
}
        

        



    


    


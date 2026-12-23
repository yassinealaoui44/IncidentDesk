package ma.itsm.incidentdesk.model;

public class Technician {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String specialty;
    private boolean available;

    public Technician(Long id,String firstName, String lastName,String email,String specialty,boolean available ){
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.specialty = specialty;
        this.available = available;
    }
    public Technician(String firstName,String lastName,String email,String specialty){
        this(null,firstName,lastName,email,specialty,true);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSpecialty() {
        return specialty;
    }

    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public String toString() {
        return "Technician{" +
                "id=" + id +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", email='" + email + '\'' +
                ", specialty='" + specialty + '\'' +
                ", available=" + available +
                '}';
    }
}

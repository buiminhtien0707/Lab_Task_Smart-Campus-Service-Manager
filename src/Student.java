public class Student {
    private String id;
    private String name;
    private String program;
    private String course;
    private String serviceType;

    public Student(String id, String name, String program, String course, String serviceType) {
        this.id = id;
        this.name = name;
        this.program = program;
        this.course = course;
        this.serviceType = serviceType;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getProgram() { return program; }
    public String getCourse() { return course; }
    public String getServiceType() { return serviceType; }

    @Override
    public String toString() {
        return "ID: " + id + ", Name: " + name + ", Program: " + program + ", Course: " + course + ", Service: " + serviceType;
    }
}
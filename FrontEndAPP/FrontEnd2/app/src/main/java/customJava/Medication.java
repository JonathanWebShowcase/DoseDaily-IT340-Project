package customJava;


//Will represent each meciation we recieve to display it on a card
public class Medication {

    private int id;
    private String name;
    private String icon;
    private int day;
    private String time;
    private int frequency;

    public Medication(int id, String name, String icon, int day, String time, int frequency) {
        this.id = id;
        this.name = name;
        this.icon = icon;
        this.day = day;
        this.time = time;
        this.frequency = frequency;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getIcon() {
        return icon;
    }

    public int getDay() {
        return day;
    }

    public String getTime() {
        return time;
    }

    public int getFrequency() {
        return frequency;
    }
}

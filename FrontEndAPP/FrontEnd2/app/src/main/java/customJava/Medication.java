package customJava;

/*
====================================================================================================
                                NOTES - RecycleViews
        -This was easily my biggest hurdle when trying to implement this section of my feature so
    I want to take notes on RecycleViews

    -At its core it will take a predefined XML and treat it like an empty card that will be filled with data
    -To do this we need to have a class like this one that will represent each of the cards we want to represent




====================================================================================================
 */
//Will represent each meciation we recieve to display it on a card
public class Medication {
//1) Define all the pieces of information each of the medications should have
    //All of this will be coming from the backend and we will be assigning it to the object as they are made within HomePatient
        private int id;
        private String name;
        private String icon;
        private int day;
        private String time;
        private int frequency;
        private String taken;

//2) Constructor function for building out the object based on arguments you feed it
        public Medication(int id, String name, String icon, int day, String time, int frequency, String taken) {
            this.id = id;
            this.name = name;
            this.icon = icon;
            this.day = day;
            this.time = time;
            this.frequency = frequency;
            this.taken = taken;
        }

//3) These are our accessors, we use these to get the information associated with each of the objects we made in case we ever need them again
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

        public String getTaken() { return taken;}
}

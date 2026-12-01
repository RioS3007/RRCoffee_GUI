package main.java.model;

import java.time.LocalDate;

public class Pelanggan extends Person {
    private String noHP;

    public Pelanggan(int id, String name, String role, String gender, LocalDate birthday, boolean subscribed, String noHP) {
        super(id, name, role, gender, birthday, subscribed);
        this.noHP = noHP;
    }

    public Pelanggan(String name, String role, String gender, LocalDate birthday, boolean subscribed, String noHP) {
        this(0, name, role, gender, birthday, subscribed, noHP);
    }

    public String getNoHP() { return noHP; }
    public void setNoHP(String noHP) { this.noHP = noHP; }

    @Override
    public boolean validate() {
        return (getNoHP() != null &&
                getNoHP().matches("\\d+") &&
                getNoHP().length() >= 10 &&
                getNoHP().length() <= 13);
    }

    @Override
    public String toString() {
        return getName() + " [" + getNoHP() + "]";
    }
}
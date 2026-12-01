package main.java.model;

import java.time.LocalDate;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public abstract class Person {
    private int id;
    private final StringProperty name = new SimpleStringProperty();
    private final StringProperty role = new SimpleStringProperty();
    private final StringProperty gender = new SimpleStringProperty();
    private final ObjectProperty<LocalDate> birthday = new SimpleObjectProperty<>();
    private final BooleanProperty subscribed = new SimpleBooleanProperty();

    public Person(int id, String name, String role, String gender, LocalDate birthday, boolean subscribed) {
        setId(id);
        setName(name);
        setRole(role);
        setGender(gender);
        setBirthday(birthday);
        setSubscribed(subscribed);
    }

    public Person(String name, String role, String gender, LocalDate birthday, boolean subscribed) {
        this(0, name, role, gender, birthday, subscribed);
    }

    public abstract boolean validate();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public StringProperty nameProperty() { return name; }
    public String getName() { return name.get(); }
    public void setName(String name) { this.name.set(name); }

    public StringProperty roleProperty() { return role; }
    public String getRole() { return role.get(); }
    public void setRole(String role) { this.role.set(role); }

    public StringProperty genderProperty() { return gender; }
    public String getGender() { return gender.get(); }
    public void setGender(String gender) { this.gender.set(gender); }

    public ObjectProperty<LocalDate> birthdayProperty() { return birthday; }
    public LocalDate getBirthday() { return birthday.get(); }
    public void setBirthday(LocalDate birthday) { this.birthday.set(birthday); }

    public BooleanProperty subscribedProperty() { return subscribed; }
    public boolean getSubscribed() { return subscribed.get(); }
    public boolean isSubscribed() { return subscribed.get(); }
    public void setSubscribed(boolean subscribed) { this.subscribed.set(subscribed); }

    @Override
    public String toString() {
        return getName() + " (" + getRole() + ")";
    }
}
package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.interfaces.Searchable;
import com.airtribe.meditrack.util.Validator;

/**
 * Base class for people in the system (Doctor, Patient).
 */
public abstract class Person extends MedicalEntity implements Searchable {

    private static final long serialVersionUID = 1L;

    private String name;
    private int age;
    private String phone;
    private String email;

    protected Person(int id, String name, int age, String phone, String email) {
        super(id);
        setName(name);
        setAge(age);
        setPhone(phone);
        setEmail(email);
    }

    /** Constructor chaining: email is optional. */
    protected Person(int id, String name, int age, String phone) {
        this(id, name, age, phone, "");
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        Validator.validateName(name);
        this.name = name.trim();
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        Validator.validateAge(age);
        this.age = age;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        Validator.validatePhone(phone);
        this.phone = phone.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        Validator.validateEmail(email);
        this.email = email == null ? "" : email.trim();
    }

    @Override
    public String getSearchableText() {
        return name + " " + phone + " " + email;
    }

    @Override
    protected String details() {
        return name + ", age " + age + ", phone " + phone;
    }

    @Override
    public String toString() {
        return describe();
    }
}

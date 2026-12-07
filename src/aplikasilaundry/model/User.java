/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package aplikasilaundry.model;

/**
 *
 * @author kawal
 */
public class User {
    private final int id;
    private final String nama;
    private final String role;

    public User(int id, String nama, String role) {
        this.id = id;
        this.nama = nama;
        this.role = role;
    }

    public int getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public String getRole() {
        return role;
    }
    
    
    
}

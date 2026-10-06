package co.edu.uniajc.vetcare.util;

public class GenerarHash {

    public static void main(String[] args) {
        String password = "Adminvetcare";
        System.out.println(PasswordUtil.hash(password));
    }
}
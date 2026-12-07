package id.ac.stis.mahasiswaapp.service;

public class MahasiswaNotFoundException extends RuntimeException {
    public MahasiswaNotFoundException(String message) {
        super(message);
    }
}
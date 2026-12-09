package model;

import java.time.*; import java.time.format.*; import java.util.*;
import model.*; import controller.*; import command.*; import service.*; import state.*; import strategy.*; import observer.*;

public class Registration {
    private final int id;
    private final Participant participant;
    private RegistrationStatus status;
    private final LocalDateTime registrationDate = LocalDateTime.now();

    public Registration(int id, Participant participant, RegistrationStatus status) {
        this.id = id; this.participant = participant; this.status = status;
    }
    public int getId() { return id; }
    public Participant getParticipant() { return participant; }
    public RegistrationStatus getStatus() { return status; }
    public void setStatus(RegistrationStatus status) { this.status = status; }
    public LocalDateTime getRegistrationDate() { return registrationDate; }
    public boolean isActive() { return status != RegistrationStatus.CANCELLED; }
}

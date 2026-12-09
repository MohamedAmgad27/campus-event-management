package model;

import java.util.Objects;

public class Participant {
    private final int id;
    private final String name, email;
    private final ParticipantType type;

    public Participant(int id, String name, String email, ParticipantType type) {
        if (id <= 0)
            throw new IllegalArgumentException("ID must be positive");
        if (name == null || name.isBlank() || email == null || email.isBlank())
            throw new IllegalArgumentException("Name and email are required");
        this.id = id;
        this.name = name.trim();
        this.email = email.trim();
        this.type = Objects.requireNonNull(type);
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public ParticipantType getType() {
        return type;
    }
}

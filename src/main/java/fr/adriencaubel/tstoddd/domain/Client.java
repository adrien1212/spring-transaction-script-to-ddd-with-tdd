package fr.adriencaubel.tstoddd.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.Period;

@Entity
@Table(name = "clients")
@Getter
@Setter
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private LocalDate birthDate;

    @Enumerated(EnumType.STRING)
    private Region region;

    protected Client() {}

    public Client(String name) {
        this.name = name;
    }

    public Client(String name, LocalDate birthDate, Region region) {
        this.name = name;
        this.birthDate = birthDate;
        this.region = region;
    }

    public boolean isAdult() {
        if (birthDate == null) {
            return false;
        }
        return Period.between(birthDate, LocalDate.now()).getYears() >= 18;
    }
}

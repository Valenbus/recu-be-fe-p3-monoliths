package com.example.demo.infrastructure.persistence.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "monolitos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MonolitoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int orden;

    @ElementCollection
    @CollectionTable(name = "monolito_caras", joinColumns = @JoinColumn(name = "monolito_id"))
    @Builder.Default
    private List<CaraEmbeddable> caras = new ArrayList<>();
}

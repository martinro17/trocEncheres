package fr.eni.trocencheres.validation;

import jakarta.validation.groups.Default;

public interface ValidationGroups {

    interface Inscription extends Default {
    }

    interface ModificationProfil extends Default {
    }
}
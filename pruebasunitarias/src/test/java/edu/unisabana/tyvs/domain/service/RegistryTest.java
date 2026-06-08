package edu.unisabana.tyvs.domain.service;

import edu.unisabana.tyvs.domain.model.*;
import org.junit.Assert;
import org.junit.Test;

public class RegistryTest {

    // --- ESCENARIO 1: Persona viva, edad válida, ID único (VALID) ---

    @Test
    public void shouldRegisterValidPerson() {
        // Arrange
        // Given: una persona viva de 30 años con un ID único de 101
        Registry registry = new Registry();
        Person person = new Person("Ana", 101, 30, Gender.FEMALE, true);

        // Act
        // When: intento registrarla
        RegisterResult result = registry.registerVoter(person);

        // Assert
        // Then: el resultado debe ser VALID
        Assert.assertEquals(RegisterResult.VALID, result);
    }

    @Test
    public void shouldAcceptAdultAt18() {
        // Arrange
        // Given: una persona viva de 18 años con un ID único de 102 (límite inferior válido de edad)
        Registry registry = new Registry();
        Person person = new Person("Sofía", 102, 18, Gender.FEMALE, true);

        // Act
        // When: intento registrarla
        RegisterResult result = registry.registerVoter(person);

        // Assert
        // Then: el resultado debe ser VALID
        Assert.assertEquals(RegisterResult.VALID, result);
    }

    @Test
    public void shouldAcceptMaxAge120() {
        // Arrange
        // Given: una persona viva de 120 años con un ID único de 103 (límite superior válido de edad)
        Registry registry = new Registry();
        Person person = new Person("Juan", 103, 120, Gender.MALE, true);

        // Act
        // When: intento registrarla
        RegisterResult result = registry.registerVoter(person);

        // Assert
        // Then: el resultado debe ser VALID
        Assert.assertEquals(RegisterResult.VALID, result);
    }

    // --- ESCENARIO 2: Persona muerta (DEAD) ---

    @Test
    public void shouldRejectDeadPerson() {
        // Arrange
        // Given: una persona muerta de 40 años
        Registry registry = new Registry();
        Person dead = new Person("Carlos", 201, 40, Gender.MALE, false);

        // Act
        // When: intento registrarla
        RegisterResult result = registry.registerVoter(dead);

        // Assert
        // Then: el resultado debe ser DEAD
        Assert.assertEquals(RegisterResult.DEAD, result);
    }

    // --- ESCENARIO 3: Persona menor de edad (UNDERAGE) ---

    @Test
    public void shouldRejectUnderageAt17() {
        // Arrange
        // Given: una persona viva de 17 años (límite superior de menores de edad)
        Registry registry = new Registry();
        Person person = new Person("Felipe", 301, 17, Gender.MALE, true);

        // Act
        // When: intento registrarla
        RegisterResult result = registry.registerVoter(person);

        // Assert
        // Then: el resultado debe ser UNDERAGE
        Assert.assertEquals(RegisterResult.UNDERAGE, result);
    }

    @Test
    public void shouldRejectUnderageAt0() {
        // Arrange
        // Given: una persona viva de 0 años (límite inferior de menores de edad)
        Registry registry = new Registry();
        Person person = new Person("Bebé", 302, 0, Gender.UNIDENTIFIED, true);

        // Act
        // When: intento registrarla
        RegisterResult result = registry.registerVoter(person);

        // Assert
        // Then: el resultado debe ser UNDERAGE
        Assert.assertEquals(RegisterResult.UNDERAGE, result);
    }

    // --- ESCENARIO 4: Persona con edad inválida menor a 0 o mayor a 120 (INVALID_AGE) ---

    @Test
    public void shouldRejectInvalidAgeNegative() {
        // Arrange
        // Given: una persona viva de -1 años (borde inferior inválido)
        Registry registry = new Registry();
        Person person = new Person("Invalido1", 401, -1, Gender.UNIDENTIFIED, true);

        // Act
        // When: intento registrarla
        RegisterResult result = registry.registerVoter(person);

        // Assert
        // Then: el resultado debe ser INVALID_AGE
        Assert.assertEquals(RegisterResult.INVALID_AGE, result);
    }

    @Test
    public void shouldRejectInvalidAgeOver120() {
        // Arrange
        // Given: una persona viva de 121 años (borde superior inválido)
        Registry registry = new Registry();
        Person person = new Person("Invalido2", 402, 121, Gender.UNIDENTIFIED, true);

        // Act
        // When: intento registrarla
        RegisterResult result = registry.registerVoter(person);

        // Assert
        // Then: el resultado debe ser INVALID_AGE
        Assert.assertEquals(RegisterResult.INVALID_AGE, result);
    }

    // --- ESCENARIO 5: ID inválido (INVALID) ---

    @Test
    public void shouldRejectWhenIdIsZero() {
        // Arrange
        // Given: una persona viva de 25 años con ID = 0
        Registry registry = new Registry();
        Person person = new Person("Marta", 0, 25, Gender.FEMALE, true);

        // Act
        // When: intento registrarla
        RegisterResult result = registry.registerVoter(person);

        // Assert
        // Then: el resultado debe ser INVALID
        Assert.assertEquals(RegisterResult.INVALID, result);
    }

    @Test
    public void shouldRejectWhenIdIsNegative() {
        // Arrange
        // Given: una persona viva de 25 años con ID = -10
        Registry registry = new Registry();
        Person person = new Person("Marta", -10, 25, Gender.FEMALE, true);

        // Act
        // When: intento registrarla
        RegisterResult result = registry.registerVoter(person);

        // Assert
        // Then: el resultado debe ser INVALID
        Assert.assertEquals(RegisterResult.INVALID, result);
    }

    // --- ESCENARIO 6: Persona duplicada (DUPLICATED) ---

    @Test
    public void shouldRejectDuplicatedId() {
        // Arrange
        // Given: un registro y una persona ya registrada con ID 501
        Registry registry = new Registry();
        Person p1 = new Person("Mateo", 501, 28, Gender.MALE, true);
        Person p2 = new Person("Mateo Duplicado", 501, 32, Gender.MALE, true);
        registry.registerVoter(p1);

        // Act
        // When: intento registrar una segunda persona con el mismo ID
        RegisterResult result = registry.registerVoter(p2);

        // Assert
        // Then: el resultado debe ser DUPLICATED
        Assert.assertEquals(RegisterResult.DUPLICATED, result);
    }

    // --- ESCENARIO 7: Validación defensiva de persona nula (INVALID) ---

    @Test
    public void shouldReturnInvalidWhenPersonIsNull() {
        // Arrange
        // Given: una referencia a persona que es null
        Registry registry = new Registry();
        Person person = null;

        // Act
        // When: intento registrarla
        RegisterResult result = registry.registerVoter(person);

        // Assert
        // Then: el resultado debe ser INVALID
        Assert.assertEquals(RegisterResult.INVALID, result);
    }
}

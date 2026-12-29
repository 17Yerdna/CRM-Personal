package com.crm.personal.infrastructure.persistence.contact;

import com.crm.personal.domain.contact.model.Contact;
import com.crm.personal.domain.contact.model.ContactId;
import com.crm.personal.domain.contact.model.ContactName;
import com.crm.personal.domain.contact.model.Dni;
import com.crm.personal.domain.dynamicfield.model.DynamicFieldId;
import com.crm.personal.domain.dynamicfield.model.DynamicFieldValue;
import com.crm.personal.infrastructure.persistence.model.CampoDinamico;
import com.crm.personal.infrastructure.persistence.model.CampoDinamicoValor;
import com.crm.personal.infrastructure.persistence.model.Contacto;
import com.crm.personal.infrastructure.persistence.repository.ContactoRepository;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ContactJpaAdapterTest {

    @Test
    void updatesDynamicFieldValuesWithoutDuplicatingContactFieldPair() {
        ContactoRepository repository = mock(ContactoRepository.class);
        ContactJpaAdapter adapter = new ContactJpaAdapter(repository, new ContactJpaMapper());
        Contacto existing = existingContactWithDynamicField();

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);
        doAnswer(invocation -> {
            assertTrue(existing.getCamposDinamicos().isEmpty());
            return null;
        }).when(repository).flush();

        adapter.save(new Contact(
            new ContactId(1L),
            new ContactName("Andrea"),
            new Dni("12345678"),
            "Nueva direccion",
            null,
            Set.of(),
            List.of(new DynamicFieldValue(null, new DynamicFieldId(10L), "valor actualizado")),
            null,
            null
        ));

        verify(repository).flush();
        assertEquals(1, existing.getCamposDinamicos().size());
        assertEquals(10L, existing.getCamposDinamicos().getFirst().getCampo().getId());
        assertEquals("valor actualizado", existing.getCamposDinamicos().getFirst().getValor());
    }

    private Contacto existingContactWithDynamicField() {
        Contacto contacto = new Contacto();
        contacto.setId(1L);
        contacto.setNombre("Andrea");
        contacto.setDni("12345678");
        contacto.setDireccion("Direccion anterior");
        contacto.setCamposDinamicos(new ArrayList<>());

        CampoDinamico campo = new CampoDinamico();
        campo.setId(10L);
        campo.setNombre("Telefono");
        campo.setTipo("TEXT");
        campo.setActivo(true);

        CampoDinamicoValor valor = new CampoDinamicoValor();
        valor.setId(100L);
        valor.setContacto(contacto);
        valor.setCampo(campo);
        valor.setValor("valor anterior");
        contacto.getCamposDinamicos().add(valor);
        return contacto;
    }
}

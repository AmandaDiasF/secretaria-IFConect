package ifsuldeminas.edu.br.documentos.repository;

import ifsuldeminas.edu.br.documentos.domain.RegistroAcademico;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegistroAcademicoRepository extends JpaRepository<RegistroAcademico, String> {
}

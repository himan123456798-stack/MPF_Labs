package sumdu.edu.ua.core.architecture;

import org.junit.jupiter.api.Test;
import com.tngtech.archunit.core.importer.*;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.*;

public class ArchitectureTest {

    @Test
    void dependencies() {
        noClasses()
                .that().resideInAPackage("..core..")
                .should().dependOnClassesThat().resideInAnyPackage("java.sql..", "javax.sql..", "jakarta.servlet..", "javax.servlet..", "..persistence..", "..web..")
                .check(new ClassFileImporter().withImportOption(new ImportOption.DoNotIncludeTests())
                .importPackages("sumdu.edu.ua"));
    }
}

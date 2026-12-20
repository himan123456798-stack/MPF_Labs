package sumdu.edu.ua.persistence.architecture;

import org.junit.jupiter.api.Test;
import com.tngtech.archunit.core.importer.*;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.*;

public class ArchitectureTest {

    @Test
    void dependencies() {
        classes()
                .that().haveSimpleNameStartingWith("Jdbc")
                .should().resideInAPackage("..persistence..")
                .check(new ClassFileImporter().withImportOption(new ImportOption.DoNotIncludeTests())
                .importPackages("sumdu.edu.ua"));
    }
}

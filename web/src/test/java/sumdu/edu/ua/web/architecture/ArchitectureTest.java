package sumdu.edu.ua.web.architecture;

import org.junit.jupiter.api.Test;
import com.tngtech.archunit.core.importer.*;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.*;

public class ArchitectureTest {

    @Test
    void dependencies() {
        noClasses()
                .that().resideInAPackage("..web..")
                .should().dependOnClassesThat().resideInAPackage("..persistence..")
                .check(new ClassFileImporter().withImportOption(new ImportOption.DoNotIncludeTests())
                .importPackages("sumdu.edu.ua"));
    }

    @Test
    void locations() {
        var c = new ClassFileImporter().withImportOption(new ImportOption.DoNotIncludeTests()).importPackages("sumdu.edu.ua");
        classes().that().haveSimpleNameEndingWith("Servlet").should().resideInAPackage("..web..").check(c);
        classes().that().haveSimpleNameStartingWith("Jdbc").should().resideInAPackage("..persistence..").check(c);
    }
}

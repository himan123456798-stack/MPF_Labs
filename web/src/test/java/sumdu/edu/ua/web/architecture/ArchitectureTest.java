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
        classes().that().areAnnotatedWith(org.springframework.web.bind.annotation.RestController.class)
                .should().resideInAPackage("..web.http..").check(c);
        noClasses().that().resideInAPackage("..web.http..")
                .should().beAssignableTo(jakarta.servlet.http.HttpServlet.class).check(c);
        noClasses().that().resideInAPackage("sumdu.edu.ua..")
                .should().dependOnClassesThat().resideInAnyPackage("java.sql..", "javax.sql..").check(c);
    }
}

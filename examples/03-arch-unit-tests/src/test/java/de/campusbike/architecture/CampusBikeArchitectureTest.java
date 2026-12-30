package de.campusbike.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.onionArchitecture;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

@AnalyzeClasses(
        packages = "de.campusbike",
        importOptions = {ImportOption.DoNotIncludeTests.class, ImportOption.DoNotIncludeJars.class}
)
public class CampusBikeArchitectureTest {

    @ArchTest
    public void allClassesResideInAllowedPackages(JavaClasses classes) {
        var rules = classes()
                .should().resideInAnyPackage(
                        "de.campusbike.domain..",
                        "de.campusbike.application..",
                        "de.campusbike.adapter.in.web..",
                        "de.campusbike.adapter.out.persistence..",
                        "de.campusbike.application.port.in..",
                        "de.campusbike.application.port.out..",
                        "de.campusbike.application.service..",
                        "de.campusbike"
                );

        rules.check(classes);
    }

    /**
     * This test checks if the CampusBike application follows the predefined onion architecture.
     * Documentation uses onion architecture as a synonym for ports and adapters architecture pattern.
     * Source: https://www.archunit.org/userguide/html/000_Index.html#_onion_architecture
     */
    @ArchTest
    public void followsPreDefinedOnionArchitecture(JavaClasses classes) {
        var rules = onionArchitecture().domainModels("de.campusbike.domain..")
                .applicationServices("de.campusbike.application..")
                .adapter("persistence", "de.campusbike.adapter.out.persistence..")
                .adapter("web", "de.campusbike.adapter.in.web..").withOptionalLayers(true)
                .because("We want to follow the ports and adapters architecture pattern");

        rules.check(classes);
    }

    @ArchTest
    public void coreKnowsNoAdapters(JavaClasses classes) {
        var rules = noClasses()
                .that().resideInAnyPackage("de.campusbike.domain..", "de.campusbike.application..")
                .should().dependOnClassesThat().resideInAnyPackage("de.campusbike.adapter..")
        ;

        rules.check(classes);
    }

    @ArchTest
    public void coreKnowsNoFrameworks(JavaClasses classes) {
        var rules = classes()
                .that().resideInAnyPackage("de.campusbike.domain..", "de.campusbike.application..")
                .should().onlyDependOnClassesThat()
                .resideInAnyPackage("de.campusbike.domain..", "de.campusbike.application..", "java..");
        rules.check(classes);
    }
    
    @ArchTest
    public void portsAreInterfaces(JavaClasses classes) {
        var rules = classes()
                .that().resideInAnyPackage("de.campusbike.application.port.in", "de.campusbike.application.port.out")
                .and().haveNameMatching(".*(UseCase|Port|Query)")
                .should().beInterfaces();
        rules.check(classes);
    }

    @ArchTest
    public void portsKnowNoServices(JavaClasses classes) {
        var rules = noClasses()
                .that().resideInAnyPackage("de.campusbike.application.port..")
                .should().dependOnClassesThat().resideInAnyPackage("de.campusbike.application.service..");
        rules.check(classes);
    }

    @ArchTest
    public void domainKnowsNoApplication(JavaClasses classes) {
        var rules = noClasses()
                .that().resideInAnyPackage("de.campusbike.domain..")
                .should().dependOnClassesThat().resideInAnyPackage("de.campusbike.application..");
        rules.check(classes);
    }

    @ArchTest
    public void incomingAdapterKnowsOnlyIncomingPorts(JavaClasses classes) {
        var rules = noClasses()
                .that().resideInAnyPackage("de.campusbike.adapter.in..")
                .should().dependOnClassesThat().resideInAnyPackage("de.campusbike.domain..",
                        "de.campusbike.adapter.out..", "de.campusbike.application.port.out..",
                        "de.campusbike.application.service..");
        rules.check(classes);
    }
        
    @ArchTest
    public void outgoingAdapterKnowsOnlyOutgoingPorts(JavaClasses classes) {
        var rules = noClasses()
                .that().resideInAnyPackage("de.campusbike.adapter.out..")
                .should().dependOnClassesThat().resideInAnyPackage("de.campusbike.domain..",
                        "de.campusbike.adapter.in..", "de.campusbike.application.port.in..",
                        "de.campusbike.application.service..");
        rules.check(classes);
    }
    
    @ArchTest
    public void adaptersKnowNoAdapters(JavaClasses classes) {
        var rules = slices().matching("de.campusbike.adapter.(*).(*)..").should().notDependOnEachOther();
        rules.check(classes);
    }
}

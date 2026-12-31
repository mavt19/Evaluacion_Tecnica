package pe.com.scotiabank.mfunds.products;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption.DoNotIncludeTests;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(
    packages = "pe.com.scotiabank.mfunds.products",
    importOptions = DoNotIncludeTests.class)
class ArchitectureTest {

  @ArchTest
  static final ArchRule domainIsIsolated =
      noClasses()
          .that()
          .resideInAPackage("..domain..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage("..application..", "..adapters..", "org.springframework..");

  @ArchTest
  static final ArchRule applicationDoesNotKnowAdaptersNorSpring =
      noClasses()
          .that()
          .resideInAPackage("..application..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage("..adapters..", "org.springframework..");

  @ArchTest
  static final ArchRule webDoesNotKnowPersistence =
      noClasses()
          .that()
          .resideInAPackage("..adapters.web..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage("..adapters.repository..", "..application.ports.output..");
}


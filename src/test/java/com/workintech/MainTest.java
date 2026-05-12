package com.workintech;

import com.workintech.s17d2.S17d2Application;
import com.workintech.s17d2.model.Developer;
import com.workintech.s17d2.model.Developer.Experience;
import com.workintech.s17d2.model.JuniorDeveloper;
import com.workintech.s17d2.model.MidDeveloper;
import com.workintech.s17d2.model.SeniorDeveloper;
import com.workintech.s17d2.rest.DeveloperController;
import com.workintech.s17d2.s17d2.tax.DeveloperTax;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.core.env.Environment;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

// Statik Importlar - Metodların çalışması için bunlar şart
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(classes = S17d2Application.class) // Buraya ana uygulama sınıfını açıkça yaz
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@ExtendWith(ResultAnalyzer.class)
class MainTest {

    private final DeveloperTax developerTax = new DeveloperTax();
    @Autowired
    private Environment env;
    private DeveloperController controller;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private DeveloperTax mockDeveloperTaxForController;
    @Test
    @DisplayName("Test Developer Creation")
    void testDeveloperCreation() {

        int expectedId = 1;
        String expectedName = "John Doe";
        double expectedSalary = 1000.0;
        Developer.Experience expectedExperience = Developer.Experience.JUNIOR;
        
        Developer developer = new Developer(expectedId, expectedName, expectedSalary, expectedExperience);

        
        int actualId = developer.getId();
        String actualName = developer.getName();
        double actualSalary = developer.getSalary();
        Developer.Experience actualExperience = developer.getExperience();

        
        assertEquals(expectedId, actualId, "The ID should match the expected value.");
        assertEquals(expectedName, actualName, "The name should match the expected value.");
        assertEquals(expectedSalary, actualSalary, "The salary should match the expected value.");
        assertEquals(expectedExperience, actualExperience, "The experience should match the expected value.");


    }

    @Test
    @DisplayName("Test Experience Enum Values")
    void testEnumValuesExist() {
        
        assertTrue(containsEnumValue("JUNIOR"), "JUNIOR should be a valid Experience enum value.");
        assertTrue(containsEnumValue("MID"), "MID should be a valid Experience enum value.");
        assertTrue(containsEnumValue("SENIOR"), "SENIOR should be a valid Experience enum value.");
    }

    private boolean containsEnumValue(String value) {
        for (Developer.Experience experience : Developer.Experience.values()) {
            if (experience.name().equals(value)) {
                return true;
            }
        }
        return false;
    }

    @Test
    @DisplayName("Test JuniorDeveloper Existence and Inheritance")
    void testJuniorDeveloperExistenceAndInheritance() {

        JuniorDeveloper juniorDeveloper = new JuniorDeveloper(1, "Test Developer", 50000.0);
        assertTrue(juniorDeveloper instanceof Developer, "JuniorDeveloper should extend Developer.");
        assertEquals(Developer.Experience.JUNIOR, juniorDeveloper.getExperience(), "Experience should be JUNIOR.");
    }
    @Test
    @DisplayName("Test MidDeveloper Existence and Inheritance")
    void testMidDeveloperExistenceAndInheritance() {

        MidDeveloper midDeveloper = new MidDeveloper(1, "Test Developer", 60000.0);
        assertTrue(midDeveloper instanceof Developer, "MidDeveloper should extend Developer.");
        assertEquals(Developer.Experience.MID, midDeveloper.getExperience(), "Experience should be MID.");
    }

    @Test
    @DisplayName("Test SeniorDeveloper Existence and Inheritance")
    void testSeniorDeveloperExistenceAndInheritance() {

        SeniorDeveloper seniorDeveloper = new SeniorDeveloper(1, "Test Developer", 80000.0);
        assertTrue(seniorDeveloper instanceof Developer, "SeniorDeveloper should extend Developer.");
        assertEquals(Developer.Experience.SENIOR, seniorDeveloper.getExperience(), "Experience should be SENIOR.");
    }
    
    
    
    /*-------------------DeveloperTaxTest-------------------*/




    @Test
    @DisplayName("Test Get Simple Tax Rate")
    void testGetSimpleTaxRate() {
        Double expectedSimpleTaxRate = 15d; 
        assertEquals(expectedSimpleTaxRate, developerTax.getSimpleTaxRate(), "The simple tax rate should be correct.");
    }

    @Test
    @DisplayName("Test Get Middle Tax Rate")
    void testGetMiddleTaxRate() {
        Double expectedMiddleTaxRate = 25d; 
        assertEquals(expectedMiddleTaxRate, developerTax.getMiddleTaxRate(), "The middle tax rate should be correct.");
    }

    @Test
    @DisplayName("Test Get Upper Tax Rate")
    void testGetUpperTaxRate() {
        Double expectedUpperTaxRate = 35d; 
        assertEquals(expectedUpperTaxRate, developerTax.getUpperTaxRate(), "The upper tax rate should be correct.");
    }


    /*-------------------DeveloperControllerTest-------------------*/


    @BeforeEach
    void setup() throws Exception {
        controller = new DeveloperController(new DeveloperTax());
        // Simulate @PostConstruct call if necessary. In reality, this is managed by Spring.
        controller.init();
        Developer developer = new Developer(1, "Initial Developer", 5000.0, Experience.JUNIOR);
        mockMvc.perform(MockMvcRequestBuilders.post("/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(developer)))
                .andExpect(MockMvcResultMatchers.status().isCreated());
    }

    @Test
    @DisplayName("application properties istenilenler eklendi mi?")
    void serverPortIsSetTo8585() {

        String serverPort = env.getProperty("server.port");
        assertEquals("8585", serverPort);

        String contextPath = env.getProperty("server.servlet.context-path");
        assertNotNull(contextPath);
        assertEquals("/workintech", contextPath);

        //management.info.env.enabled
        String managementInfoEnvEnabled = env.getProperty("management.info.env.enabled");
        assertNotNull(managementInfoEnvEnabled);
        assertEquals("true", managementInfoEnvEnabled);


        //management.endpoints.web.exposure.include
        String managementEndpointsWebExposureInclude = env.getProperty("management.endpoints.web.exposure.include");
        assertNotNull(managementEndpointsWebExposureInclude);
        assertEquals("true", managementEndpointsWebExposureInclude);



        String infoAppName= env.getProperty("info.app.name");
        assertNotNull(infoAppName);
        //info.app.description
        String infoAppDescription= env.getProperty("info.app.description");
        assertNotNull(infoAppDescription);

        //info.app.version
        String infoAppVersion= env.getProperty("info.app.version");
        assertNotNull(infoAppVersion);

    }

    @Test
    @DisplayName("DeveloperController:DeveloperMapCheck")
    @Order(1)
    void developersMapShouldNotBeNullAfterInitialization() {
        assertNotNull(controller.developers, "The developers map should be initialized (not null) after @PostConstruct");
    }

    @Test
    @DisplayName("DeveloperController:AddDeveloper")
    @Order(2)
    void testAddDeveloper() throws Exception {
        Developer newDeveloper = new Developer(2, "New Developer", 6000.0, Experience.MID);
        mockMvc.perform(MockMvcRequestBuilders.post("/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newDeveloper)))
                .andExpect(MockMvcResultMatchers.status().isCreated());
    }

    @Test
    @DisplayName("DeveloperController:GetAllDevelopers")
    @Order(3)
    void testGetAllDevelopers() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/developers"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$").isArray())
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].id").exists());
    }

    @Test
    @DisplayName("DeveloperController:GetDeveloperById")
    @Order(4)
    void testGetDeveloperById() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/developers/{id}", 1))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    @Test
    @DisplayName("DeveloperController:UpdateDeveloper")
    @Order(5)
    void testUpdateDeveloper() throws Exception {
        Developer updatedDeveloper = new Developer(1, "Updated Developer", 7000.0, Experience.SENIOR);
        mockMvc.perform(MockMvcRequestBuilders.put("/developers/{id}", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedDeveloper)))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    @Test
    @DisplayName("DeveloperController:DeleteDeveloper")
    @Order(6)
    void testDeleteDeveloper() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.delete("/developers/{id}", 1))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }
}

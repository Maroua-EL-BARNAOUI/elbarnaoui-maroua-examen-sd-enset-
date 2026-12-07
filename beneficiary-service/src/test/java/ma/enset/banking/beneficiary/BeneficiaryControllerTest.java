package ma.enset.banking.beneficiary;

import ma.enset.banking.beneficiary.aggregates.PersonType;
import ma.enset.banking.beneficiary.commands.BeneficiaryCommandController;
import ma.enset.banking.beneficiary.commands.CreateBeneficiaryCommand;
import ma.enset.banking.beneficiary.exceptions.BeneficiaryExceptionHandler;
import ma.enset.banking.beneficiary.exceptions.InvalidBeneficiaryException;
import ma.enset.banking.beneficiary.query.BeneficiaryQueries;
import ma.enset.banking.beneficiary.query.BeneficiaryQueryController;
import ma.enset.banking.beneficiary.query.BeneficiaryView;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.messaging.responsetypes.ResponseType;
import org.axonframework.queryhandling.QueryGateway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class BeneficiaryControllerTest {

    private static final String CREATE = "/api/beneficiaries/commands/create";
    private static final String VALID_RIB = "999000000000000000000170";
    private static final String REQUEST = """
            {"nom":"%s","prenom":"Lina","rib":"%s","typePersonne":"PHYSIQUE"}
            """;

    private final CommandGateway commands = mock(CommandGateway.class);
    private final QueryGateway queries = mock(QueryGateway.class);
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(
                        new BeneficiaryCommandController(commands), new BeneficiaryQueryController(queries))
                .setControllerAdvice(new BeneficiaryExceptionHandler())
                .build();
    }

    @Test
    void createReturns201AndResourceLocation() throws Exception {
        when(commands.send(any(CreateBeneficiaryCommand.class)))
                .thenReturn(CompletableFuture.completedFuture(null));

        mvc.perform(post(CREATE).contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST.formatted("Amrani", VALID_RIB)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isString())
                .andExpect(header().exists("Location"));
    }

    @Test
    void invalidRibReturns400WithBusinessMessage() throws Exception {
        when(commands.send(any(CreateBeneficiaryCommand.class)))
                .thenReturn(CompletableFuture.failedFuture(new InvalidBeneficiaryException("RIB invalide.")));

        mvc.perform(post(CREATE).contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST.formatted("Amrani", "123")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("RIB invalide."));
    }

    @Test
    void blankNameIsRejectedBeforeDispatch() throws Exception {
        mvc.perform(post(CREATE).contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST.formatted("", VALID_RIB)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Le nom est obligatoire."));
        verifyNoInteractions(commands);
    }

    @Test
    void queryReturnsReadProjection() throws Exception {
        UUID id = UUID.randomUUID();
        var view = new BeneficiaryView(id, "Amrani", "Lina", VALID_RIB, PersonType.PHYSIQUE);
        when(queries.query(eq(new BeneficiaryQueries.FindById(id)),
                        ArgumentMatchers.<ResponseType<Optional<BeneficiaryView>>>any()))
                .thenReturn(CompletableFuture.completedFuture(Optional.of(view)));

        mvc.perform(get("/api/beneficiaries/queries/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.nom").value("Amrani"));
    }

    @Test
    void missingBeneficiaryReturns404() throws Exception {
        UUID id = UUID.randomUUID();
        when(queries.query(eq(new BeneficiaryQueries.FindById(id)),
                        ArgumentMatchers.<ResponseType<Optional<BeneficiaryView>>>any()))
                .thenReturn(CompletableFuture.completedFuture(Optional.empty()));

        mvc.perform(get("/api/beneficiaries/queries/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Bénéficiaire introuvable."));
    }
}

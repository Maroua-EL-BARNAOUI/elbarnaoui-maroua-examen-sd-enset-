package ma.enset.banking.transfer;

import ma.enset.banking.transfer.commands.CancelTransferCommand;
import ma.enset.banking.transfer.commands.CreateTransferCommand;
import ma.enset.banking.transfer.commands.TransferCommandController;
import ma.enset.banking.transfer.exceptions.TransferExceptionHandler;
import ma.enset.banking.transfer.exceptions.TransferRuleException;
import ma.enset.banking.transfer.query.TransferQueryController;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.queryhandling.QueryGateway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TransferControllerTest {

    private static final String CREATE = "/api/transfers/commands/create";
    private static final String BODY = """
            {"beneficiaryId":"c3987f0c-2720-454c-a9d4-7a812c2ebbd1","ribSource":"999000000000000000000170",
             "montant":%s,"type":"NORMAL"}
            """;

    private final CommandGateway gateway = mock(CommandGateway.class);
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new TransferCommandController(gateway),
                        new TransferQueryController(mock(QueryGateway.class)))
                .setControllerAdvice(new TransferExceptionHandler())
                .build();
    }

    @Test
    void returns201ForNewTransfer() throws Exception {
        when(gateway.send(any(CreateTransferCommand.class))).thenReturn(CompletableFuture.completedFuture(null));
        mvc.perform(post(CREATE).contentType(MediaType.APPLICATION_JSON).content(BODY.formatted("150.25")))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isString());
    }

    @Test
    void mapsInsufficientBalanceTo400() throws Exception {
        when(gateway.send(any(CreateTransferCommand.class)))
                .thenReturn(CompletableFuture.failedFuture(new TransferRuleException(
                        TransferRuleException.Code.INSUFFICIENT_FUNDS, "Solde insuffisant.")));
        mvc.perform(post(CREATE).contentType(MediaType.APPLICATION_JSON).content(BODY.formatted("21001")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Solde insuffisant."));
    }

    @Test
    void mapsTerminalTransitionTo409() throws Exception {
        when(gateway.send(any(CancelTransferCommand.class)))
                .thenReturn(CompletableFuture.failedFuture(new TransferRuleException(
                        TransferRuleException.Code.INVALID_TRANSITION, "Transition interdite.")));
        mvc.perform(put("/api/transfers/commands/{id}/cancel", UUID.randomUUID()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Transition interdite."));
    }
}

package ma.enset.banking.transfer.mcp;

import ma.enset.banking.transfer.aggregates.TransferStatus;
import ma.enset.banking.transfer.query.TransferQueries;
import ma.enset.banking.transfer.query.TransferView;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class TransferTools {

    private final QueryGateway queryGateway;

    public TransferTools(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @Bean
    public ToolCallbackProvider toolCallbacks() {
        return MethodToolCallbackProvider.builder().toolObjects(this).build();
    }

    @Tool(description = "Consulte la liste des virements.")
    public List<TransferView> listTransfers() {
        return queryGateway.query(new TransferQueries.FindAll(),
                ResponseTypes.multipleInstancesOf(TransferView.class)).join();
    }

    @Tool(description = "Consulte un virement par son identifiant.")
    public TransferView getTransferById(@ToolParam(description = "Identifiant UUID") UUID id) {
        return queryGateway.query(new TransferQueries.FindById(id),
                ResponseTypes.optionalInstanceOf(TransferView.class)).join().orElse(null);
    }

    @Tool(description = "Consulte les virements d’un bénéficiaire.")
    public List<TransferView> getTransfersByBeneficiary(
            @ToolParam(description = "Identifiant UUID du bénéficiaire") UUID beneficiaryId) {
        return queryGateway.query(new TransferQueries.FindByBeneficiary(beneficiaryId),
                ResponseTypes.multipleInstancesOf(TransferView.class)).join();
    }

    @Tool(description = "Consulte les virements par état PENDING, EXECUTED, REJECTED ou CANCELED.")
    public List<TransferView> getTransfersByStatus(@ToolParam(description = "État du virement") TransferStatus status) {
        return queryGateway.query(new TransferQueries.FindByStatus(status),
                ResponseTypes.multipleInstancesOf(TransferView.class)).join();
    }
}

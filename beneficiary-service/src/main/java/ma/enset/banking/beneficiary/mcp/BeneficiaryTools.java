package ma.enset.banking.beneficiary.mcp;

import ma.enset.banking.beneficiary.query.BeneficiaryQueries;
import ma.enset.banking.beneficiary.query.BeneficiaryView;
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
public class BeneficiaryTools {

    private final QueryGateway queryGateway;

    public BeneficiaryTools(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @Bean
    public ToolCallbackProvider toolCallbacks() {
        return MethodToolCallbackProvider.builder().toolObjects(this).build();
    }

    @Tool(description = "Consulte la liste des bénéficiaires.")
    public List<BeneficiaryView> listBeneficiaries() {
        return queryGateway.query(new BeneficiaryQueries.FindAll(),
                ResponseTypes.multipleInstancesOf(BeneficiaryView.class)).join();
    }

    @Tool(description = "Consulte un bénéficiaire par son identifiant.")
    public BeneficiaryView getBeneficiaryById(@ToolParam(description = "Identifiant UUID") UUID id) {
        return queryGateway.query(new BeneficiaryQueries.FindById(id),
                ResponseTypes.optionalInstanceOf(BeneficiaryView.class)).join().orElse(null);
    }
}

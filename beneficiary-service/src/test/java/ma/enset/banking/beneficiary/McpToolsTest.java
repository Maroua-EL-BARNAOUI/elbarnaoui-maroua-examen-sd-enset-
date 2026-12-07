package ma.enset.banking.beneficiary;

import ma.enset.banking.beneficiary.mcp.BeneficiaryTools;
import org.axonframework.queryhandling.QueryGateway;
import org.junit.jupiter.api.Test;
import org.springframework.ai.tool.ToolCallback;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class McpToolsTest {

    @Test
    void registersExactlyTheReadOnlyTools() {
        ToolCallback[] tools = new BeneficiaryTools(mock(QueryGateway.class)).toolCallbacks().getToolCallbacks();

        assertThat(tools).extracting(tool -> tool.getToolDefinition().name())
                .containsExactlyInAnyOrder("listBeneficiaries", "getBeneficiaryById");
    }
}

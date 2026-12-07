package ma.enset.banking.transfer;

import ma.enset.banking.transfer.mcp.TransferTools;
import org.axonframework.queryhandling.QueryGateway;
import org.junit.jupiter.api.Test;
import org.springframework.ai.tool.ToolCallback;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class McpToolsTest {

    @Test
    void registersExactlyTheReadOnlyTools() {
        ToolCallback[] tools = new TransferTools(mock(QueryGateway.class)).toolCallbacks().getToolCallbacks();

        assertThat(tools).extracting(tool -> tool.getToolDefinition().name())
                .containsExactlyInAnyOrder("listTransfers", "getTransferById", "getTransfersByBeneficiary", "getTransfersByStatus");
    }
}

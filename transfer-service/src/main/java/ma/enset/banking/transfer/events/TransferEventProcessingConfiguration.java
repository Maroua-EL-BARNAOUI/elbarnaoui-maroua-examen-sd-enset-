package ma.enset.banking.transfer.events;

import org.axonframework.config.ConfigurerModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TransferEventProcessingConfiguration {

    @Bean
    ConfigurerModule retryFailedTransferEvents() {
        return configurer -> configurer.eventProcessing(processing ->
                processing.registerDefaultListenerInvocationErrorHandler(configuration ->
                        (error, event, handler) -> {
                            throw error;
                        }));
    }
}

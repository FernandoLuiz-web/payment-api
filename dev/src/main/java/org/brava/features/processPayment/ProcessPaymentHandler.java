package org.brava.features.processPayment;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.brava.core.handler.BusinessHandler;
import org.brava.features.grpc.PaymentProcessorClient;
import org.jboss.logging.Logger;

@ApplicationScoped
public class ProcessPaymentHandler extends BusinessHandler<ProcessPaymentRequest, ProcessPaymentResponse> {

    private static final Logger LOG = Logger.getLogger(ProcessPaymentHandler.class);

    @Inject
    PaymentProcessorClient grpcClient;

    @Override
    protected ProcessPaymentResponse handle(ProcessPaymentRequest request) {
        LOG.infof("Processing payment request - IdempotencyKey: %s", request.idempotencyKey());

        org.brava.infrastructure.grpc.PaymentRequest grpcRequest =
                org.brava.infrastructure.grpc.PaymentRequest.newBuilder()
                        .setIdempotencyKey(request.idempotencyKey())
                        .setPayerId(request.payerId())
                        .setPayeeId(request.payeeId())
                        .setAmount(request.amount().doubleValue())
                        .setCurrency(request.currency())
                        .setDescription(request.description() != null ? request.description() : "")
                        .build();

        org.brava.infrastructure.grpc.PaymentResponse grpcResponse =
                grpcClient.processPayment(grpcRequest)
                        .await()
                        .indefinitely();

        return new ProcessPaymentResponse(
                grpcResponse.getTransactionId(),
                grpcResponse.getStatus(),
                grpcResponse.getMessage()
        );
    }
}

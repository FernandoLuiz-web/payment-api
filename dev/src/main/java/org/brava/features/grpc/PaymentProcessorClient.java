package org.brava.features.grpc;

import io.quarkus.grpc.GrpcClient;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import org.brava.infrastructure.grpc.MutinyPaymentServiceGrpc;
import org.brava.infrastructure.grpc.PaymentRequest;
import org.brava.infrastructure.grpc.PaymentResponse;
import org.jboss.logging.Logger;

@ApplicationScoped
public class PaymentProcessorClient {

    private static final Logger LOG = Logger.getLogger(PaymentProcessorClient.class);

    @GrpcClient("payment-processor")
    MutinyPaymentServiceGrpc.MutinyPaymentServiceStub client;

    public Uni<PaymentResponse> processPayment(PaymentRequest request) {
        LOG.infof("Calling payment-processor via gRPC - IdempotencyKey: %s",
                request.getIdempotencyKey());

        return client.processPayment(request)
                .onItem().invoke(response ->
                        LOG.infof("Payment processed - TransactionId: %s, Status: %s",
                                response.getTransactionId(),
                                response.getStatus())
                )
                .onFailure().invoke(error ->
                        LOG.errorf(error, "Failed to process payment via gRPC")
                );
    }
}

package org.brava.features.presentation;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.brava.features.processPayment.ProcessPaymentHandler;
import org.brava.features.processPayment.ProcessPaymentRequest;
import org.brava.features.processPayment.ProcessPaymentResponse;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/api/payments")
@Tag(name = "Payments", description = "Payment processing operations")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProcessPaymentResource {

    @Inject
    ProcessPaymentHandler handler;

    @POST
    @Operation(
            summary = "Process a new payment",
            description = "Processes a payment via the payment-processor gRPC service"
    )
    @APIResponse(
            responseCode = "200",
            description = "Payment processed successfully",
            content = @Content(schema = @Schema(implementation = ProcessPaymentResponse.class))
    )
    @APIResponse(responseCode = "400", description = "Invalid request")
    @APIResponse(responseCode = "500", description = "Internal server error")
    public Response processPayment(ProcessPaymentRequest request) {
        ProcessPaymentResponse response = handler.execute(request);
        return Response.ok(response).build();
    }

}

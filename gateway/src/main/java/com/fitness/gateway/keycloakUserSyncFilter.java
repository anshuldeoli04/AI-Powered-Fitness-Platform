package com.fitness.gateway;

import com.fitness.gateway.user.RegisterRequest;
import com.fitness.gateway.user.UserService;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.text.ParseException;

@Component
@Slf4j
@RequiredArgsConstructor
public class keycloakUserSyncFilter implements WebFilter {

    private  final UserService userService;

//    private final RegisterRequest registerRequest;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String userId = exchange.getRequest().getHeaders().getFirst("X-User-Id");
        String token = exchange.getRequest().getHeaders().getFirst("Authorization");
        RegisterRequest RegisterRequest = getUserDetails(token);
        if(userId==null){
            userId= RegisterRequest.getKeyCloakId();
        }

        if(userId !=null && token!=null){
            String finalUserId = userId;
            return userService.validateUser(userId)
                    .flatMap(exist ->{
                       if(!exist){
                           if(RegisterRequest !=null){
                               return userService.registerUser(RegisterRequest)
                                       .then(Mono.empty());
                           }else {
                               return Mono.empty();
                           }
                       }else{
                           log.info("User already exist, Sync skipped for userId");
                           return Mono.empty();
                       }

                    })
                    .then(Mono.defer(() ->
                        chain.filter(exchange.mutate()
                            .request(exchange.getRequest().mutate()
                                .header("X-User-Id", finalUserId)
                                .build())
                            .build())
                    ));

        }
        return Mono.empty();
    }

    private RegisterRequest getUserDetails(String token) {
        try{
            String  tokenWithoutBearer = token.replaceAll("Bearer ", "");
            SignedJWT signedJWT = SignedJWT.parse(tokenWithoutBearer);
            JWTClaimsSet claims = signedJWT.getJWTClaimsSet();

            RegisterRequest request = new RegisterRequest();
            request.setEmail(claims.getStringClaim("email"));
            request.setKeyCloakId(claims.getStringClaim("sub"));
            request.setPassword("Dummy@123");
            request.setFirstName(claims.getStringClaim("given_name"));
            request.setLastName(claims.getStringClaim("family_name"));
            return request;


        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }
}

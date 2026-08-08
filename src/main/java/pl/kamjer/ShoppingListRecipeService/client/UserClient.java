package pl.kamjer.ShoppingListRecipeService.client;

import lombok.AllArgsConstructor;
import lombok.val;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import pl.kamjer.ShoppingListRecipeService.config.UserInfo;
import pl.kamjer.ShoppingListRecipeService.model.dto.UserRequestDto;

@Component
@AllArgsConstructor
public class UserClient {

    private final RestClient userRestClient;

    public Boolean logUser(UserRequestDto userRequestDto) {
        return userRestClient
                .post()
                .uri("/log")
                .body(userRequestDto)
                .retrieve()
                .body(Boolean.class);
    }

    public UserInfo isValid(String token) {
        return userRestClient
                .get()
                .uri("")
                .header("Authorization", "Bearer " + token)
                .retrieve()
                .body(UserInfo.class);
    }
}

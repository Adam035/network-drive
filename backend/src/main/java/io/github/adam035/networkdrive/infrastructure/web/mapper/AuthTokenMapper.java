package io.github.adam035.networkdrive.infrastructure.web.mapper;

import io.github.adam035.networkdrive.application.dto.AuthTokensResult;
import io.github.adam035.networkdrive.infrastructure.web.dto.AuthTokensResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AuthTokenMapper {

    AuthTokensResponse mapToAuthTokensResponse(AuthTokensResult authTokensResult);

}

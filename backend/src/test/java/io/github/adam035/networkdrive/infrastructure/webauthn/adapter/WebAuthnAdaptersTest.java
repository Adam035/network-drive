package io.github.adam035.networkdrive.infrastructure.webauthn.adapter;

import com.yubico.webauthn.AssertionRequest;
import com.yubico.webauthn.RegistrationResult;
import com.yubico.webauthn.RelyingParty;
import com.yubico.webauthn.StartAssertionOptions;
import com.yubico.webauthn.StartRegistrationOptions;
import com.yubico.webauthn.data.PublicKeyCredentialCreationOptions;
import com.yubico.webauthn.data.UserIdentity;
import io.github.adam035.networkdrive.application.mapper.UserIdentityMapper;
import io.github.adam035.networkdrive.domain.model.User;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static com.yubico.webauthn.data.ResidentKeyRequirement.REQUIRED;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class WebAuthnAdaptersTest {

    @Test
    void shouldRequireDiscoverableCredentialDuringRegistration() {
        RelyingParty relyingParty = mock(RelyingParty.class);
        UserIdentityMapper mapper = mock(UserIdentityMapper.class);
        User user = new User();
        UserIdentity identity = mock(UserIdentity.class);
        PublicKeyCredentialCreationOptions expected = mock(PublicKeyCredentialCreationOptions.class);
        when(mapper.mapToUserIdentity(user)).thenReturn(identity);
        when(relyingParty.startRegistration(any(StartRegistrationOptions.class))).thenReturn(expected);

        assertSame(expected, new WebAuthnRegistrationAdapter(relyingParty, mapper).startRegistration(user));

        ArgumentCaptor<StartRegistrationOptions> captor = ArgumentCaptor.forClass(StartRegistrationOptions.class);
        verify(relyingParty).startRegistration(captor.capture());
        assertSame(identity, captor.getValue().getUser());
        assertEquals(REQUIRED, captor.getValue().getAuthenticatorSelection().orElseThrow().getResidentKey().orElseThrow());
    }

    @Test
    void shouldStartAssertionThroughRelyingParty() {
        RelyingParty relyingParty = mock(RelyingParty.class);
        AssertionRequest expected = mock(AssertionRequest.class);
        when(relyingParty.startAssertion(any(StartAssertionOptions.class))).thenReturn(expected);

        assertSame(expected, new WebAuthnAssertionAdapter(relyingParty).startAssertion());
    }

}

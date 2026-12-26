/*
 * MIT Licence
 * Copyright (c) 2026 Simon Frankenberger
 *
 * Please see LICENCE.md for complete licence text.
 */
package eu.fraho.spring.securityJwt.tests.ut.service;

import eu.fraho.libs.totp.TotpException;
import eu.fraho.spring.securityJwt.base.config.TotpProperties;
import eu.fraho.spring.securityJwt.base.service.TotpService;
import eu.fraho.spring.securityJwt.base.service.TotpServiceImpl;
import eu.fraho.spring.securityJwt.base.util.TotpUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class TotpServiceTest {
    private TotpProperties getConfig() {
        return new TotpProperties();
    }

    private TotpService getNewInstance(TotpProperties totpProperties) {
        TotpServiceImpl totpService = new TotpServiceImpl();
        totpService.setTotpProperties(totpProperties);
        totpService.afterPropertiesSet();
        return totpService;
    }

    @Test
    public void testGenerateSecret() {
        TotpProperties config = getConfig();
        TotpService service = getNewInstance(config);

        String secret = service.generateSecret();
        Assertions.assertNotNull(secret, "No secret generated");
        Assertions.assertNotEquals(0, secret.length(), "No secret generated");
    }

    @Test
    public void testVerify() throws TotpException {
        TotpProperties config = getConfig();
        TotpService service = getNewInstance(config);
        String secret = service.generateSecret();

        int lastCode = TotpUtil.getCodeForTesting(secret, -1);
        int curCode = TotpUtil.getCodeForTesting(secret, 0);
        int nextCode = TotpUtil.getCodeForTesting(secret, 1);
        int invalidCode = TotpUtil.getCodeForTesting(secret, 4);

        long verifyLast = service.verifyCode(secret, lastCode, 0);
        long verifyCur = service.verifyCode(secret, curCode, 0);
        long verifyNext = service.verifyCode(secret, nextCode, 0);

        Assertions.assertNotEquals(0, verifyLast, "Last code was invalid");
        Assertions.assertEquals(verifyLast + 1, verifyCur, "Current code was invalid");
        Assertions.assertEquals(verifyCur + 1, verifyNext, "Next code was invalid");
        Assertions.assertThrows(TotpException.class, () -> service.verifyCode(secret, invalidCode, 0), "Code out of variance was valid");
    }
}

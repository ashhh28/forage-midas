package com.jpmc.midascore.component;

import com.jpmc.midascore.foundation.Balance;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BalanceController {

    @GetMapping("/balance")
    public Balance getBalance() {
        float amount = 0.0f;   // ✅ FIXED (important)

        return new Balance(amount);
    }
}

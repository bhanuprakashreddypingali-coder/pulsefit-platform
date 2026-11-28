package com.pulsefit.attendance.client;

import com.pulsefit.attendance.dto.ActiveSubscriptionDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "subscription-service")
public interface SubscriptionClient {

    @GetMapping("/subscriptions/member-code/{memberCode}/active")
    ActiveSubscriptionDto getActiveSubscriptionForMemberCode(@PathVariable("memberCode") String memberCode);
}

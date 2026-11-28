package com.pulsefit.subscription.client;

import com.pulsefit.subscription.dto.MemberDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "member-service")
public interface MemberClient {

    @GetMapping("/members/{id}")
    MemberDto getMemberById(@PathVariable("id") Long id);

    @GetMapping("/members/code/{code}")
    MemberDto getMemberByCode(@PathVariable("code") String code);
}

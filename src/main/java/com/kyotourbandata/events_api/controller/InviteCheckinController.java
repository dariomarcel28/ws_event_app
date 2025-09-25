package com.kyotourbandata.events_api.controller;

import com.kyotourbandata.events_api.core.ApiResponse;
import com.kyotourbandata.events_api.dto.CheckinRequest;
import com.kyotourbandata.events_api.dto.CheckinResult;
import com.kyotourbandata.events_api.security.JwtUser;
import com.kyotourbandata.events_api.service.InviteService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/invites")
@PreAuthorize("hasRole('HOST') or hasAuthority('ROLE_HOST') or hasAuthority('ROLE_4')")
public class InviteCheckinController {

    private final InviteService inviteService;

    public InviteCheckinController(InviteService inviteService) {
        this.inviteService = inviteService;
    }

    @PostMapping("/{code}/checkin")
    public ResponseEntity<ApiResponse<CheckinResult>> checkin(@PathVariable String code,
                                                              @RequestBody CheckinRequest body,
                                                              Authentication auth) {
        JwtUser me = (JwtUser) auth.getPrincipal();
        var res = inviteService.checkin(code, body.hitoId(), me.id());
        return ResponseEntity.ok(ApiResponse.ok(res, "Ingreso OK"));
    }
}

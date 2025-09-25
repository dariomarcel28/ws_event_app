package com.kyotourbandata.events_api.controller;

import com.kyotourbandata.events_api.core.ApiResponse;
import com.kyotourbandata.events_api.dto.InviteView;
import com.kyotourbandata.events_api.dto.RsvpRequest;
import com.kyotourbandata.events_api.service.InviteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/invites")
public class InvitePublicController {

    private final InviteService inviteService;

    public InvitePublicController(InviteService inviteService) {
        this.inviteService = inviteService;
    }

    @GetMapping("/{code}")
    public ResponseEntity<ApiResponse<InviteView>> get(@PathVariable String code) {
        var view = inviteService.loadByCode(code);
        return ResponseEntity.ok(ApiResponse.ok(view, "OK"));
    }

    @PostMapping("/{code}/rsvp")
    public ResponseEntity<ApiResponse<Object>> rsvp(@PathVariable String code, @RequestBody RsvpRequest body) {
        inviteService.rsvp(code, body);
        return ResponseEntity.ok(ApiResponse.ok(null, "RSVP registrado"));
    }
}

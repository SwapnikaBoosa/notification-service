
package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.NotificationServiceEmailSentResponseDto;
import com.example.demo.dto.OtpEmailRequestDto;
import com.example.demo.service.NotificationService;

@RequestMapping("/notification")
@RestController
public class NotificationController 
{
	@Autowired
	NotificationService notificationService;

	@PostMapping("/sendOtpEmail")
	public NotificationServiceEmailSentResponseDto sendEmail(@RequestBody OtpEmailRequestDto otpEmailRequestDto) 
	{
     return  notificationService.sendEmail(otpEmailRequestDto);
		
	}

}
 
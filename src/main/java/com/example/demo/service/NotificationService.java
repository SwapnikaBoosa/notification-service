package com.example.demo.service;

import com.example.demo.dto.NotificationServiceEmailSentResponseDto;
import com.example.demo.dto.OtpEmailRequestDto;

public interface NotificationService 
{
	public NotificationServiceEmailSentResponseDto sendEmail(OtpEmailRequestDto otpEmailRequestDto) ;

}

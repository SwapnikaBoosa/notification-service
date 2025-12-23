package com.example.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.example.demo.dto.NotificationServiceEmailSentResponseDto;
import com.example.demo.dto.OtpEmailRequestDto;

@Service
public class NotificationSeviceImpl implements NotificationService
{

	@Autowired
    private JavaMailSender mailSender;
	
	@Override
	public NotificationServiceEmailSentResponseDto  sendEmail(OtpEmailRequestDto otpEmailRequestDto) 
	{
		NotificationServiceEmailSentResponseDto  notificationServiceEmailSentResponseDto =new NotificationServiceEmailSentResponseDto();
	try
	{
		
		SimpleMailMessage mail =new SimpleMailMessage();
		
		mail.setFrom("swapnikaboosa@gmail.com");
		mail.setTo(otpEmailRequestDto.getEmail());
		mail.setSubject(otpEmailRequestDto.getSubject());
		mail.setText(otpEmailRequestDto.getMessage());
		mailSender.send(mail);
		
		
		
		notificationServiceEmailSentResponseDto.setStatus("success");
		notificationServiceEmailSentResponseDto.setStaffId(otpEmailRequestDto.getStaffId());
		notificationServiceEmailSentResponseDto.setMessage("Mail sent");
	}
	catch(Exception e)
	{

			notificationServiceEmailSentResponseDto.setStatus("Failed");
			notificationServiceEmailSentResponseDto.setStaffId(otpEmailRequestDto.getStaffId());
			notificationServiceEmailSentResponseDto.setMessage("Error while sending email: " + e.getMessage());
	}
		
		return notificationServiceEmailSentResponseDto;
	}

	
	

}

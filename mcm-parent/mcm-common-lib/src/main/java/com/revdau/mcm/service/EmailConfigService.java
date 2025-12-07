package com.revdau.mcm.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.keycloak.admin.client.Keycloak;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.revdau.mcm.config.SesClientConfig;
import com.revdau.mcm.controller.constants.AppConstants;
import com.revdau.mcm.controller.dto.CommonUtils;
import com.revdau.mcm.controller.dto.EmailConfigRequest;
import com.revdau.mcm.domain.EmailConfig;
import com.revdau.mcm.domain.User;
import com.revdau.mcm.exceptions.CustomException;
import com.revdau.mcm.repository.EmailConfigRepository;
import com.revdau.mcm.service.jwt.KeycloakService;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import software.amazon.awssdk.services.sesv2.SesV2Client;
import software.amazon.awssdk.services.sesv2.model.Body;
import software.amazon.awssdk.services.sesv2.model.Content;
import software.amazon.awssdk.services.sesv2.model.CreateCustomVerificationEmailTemplateRequest;
import software.amazon.awssdk.services.sesv2.model.DeleteCustomVerificationEmailTemplateRequest;
import software.amazon.awssdk.services.sesv2.model.DeleteEmailIdentityRequest;
import software.amazon.awssdk.services.sesv2.model.Destination;
import software.amazon.awssdk.services.sesv2.model.EmailContent;
import software.amazon.awssdk.services.sesv2.model.GetCustomVerificationEmailTemplateRequest;
import software.amazon.awssdk.services.sesv2.model.GetCustomVerificationEmailTemplateResponse;
import software.amazon.awssdk.services.sesv2.model.GetEmailIdentityRequest;
import software.amazon.awssdk.services.sesv2.model.GetEmailIdentityResponse;
import software.amazon.awssdk.services.sesv2.model.IdentityInfo;
import software.amazon.awssdk.services.sesv2.model.ListEmailIdentitiesRequest;
import software.amazon.awssdk.services.sesv2.model.ListEmailIdentitiesResponse;
import software.amazon.awssdk.services.sesv2.model.Message;
import software.amazon.awssdk.services.sesv2.model.SendCustomVerificationEmailRequest;
import software.amazon.awssdk.services.sesv2.model.SendCustomVerificationEmailResponse;
import software.amazon.awssdk.services.sesv2.model.SendEmailRequest;
import software.amazon.awssdk.services.sesv2.model.SendEmailResponse;
import software.amazon.awssdk.services.sesv2.model.SesV2Exception;

@Service
@Log4j2
@RequiredArgsConstructor
public class EmailConfigService {

    private final EmailConfigRepository emailConfigRepository;
    private  final CommonService commonService;
    private  final KeycloakService keycloakService;
    private  final SesClientConfig sesClientConfig;

    @Value("${ses.emailTemplate}")
    private String emailTemplate;

    public EmailConfig createEmailConfig(EmailConfigRequest request, String createdBy, String tenantId){

        List<EmailConfig> emailConfigs =  emailConfigRepository.findAll();
        if (!emailConfigs.isEmpty()){
            throw new CustomException("Email config is already present!");
        }

        EmailConfig emailConfig = new EmailConfig();
        emailConfig.setSenderEmail(request.getSenderEmail());
        emailConfig.setRegion(request.getRegion());
        emailConfig.setSecretKey(request.getSecretKey());
        emailConfig.setAccessKey(request.getAccessKey());

        commonService.setCreatedFields(emailConfig, createdBy, tenantId);
        return emailConfigRepository.insert(emailConfig);
    }

    public EmailConfig upadateEmailConfig(EmailConfigRequest request, String updatedBy){

        List<EmailConfig> emailConfigs =  emailConfigRepository.findAll();
        if (emailConfigs.isEmpty()){
            log.error("Email Config not found while updating");
            throw new CustomException("Email config is not present!",HttpStatusCode.valueOf(404), "ERROR_NOT_FOUND");
        }

        EmailConfig emailConfig = emailConfigs.getFirst();

        emailConfig.setSenderEmail(request.getSenderEmail());
        emailConfig.setRegion(request.getRegion());
        emailConfig.setSecretKey(request.getSecretKey());
        emailConfig.setAccessKey(request.getAccessKey());

        commonService.setUpdatedFields(emailConfig, updatedBy);
        return emailConfigRepository.save(emailConfig);
    }

    private String getSenderEmail() {
    	List<EmailConfig> emailConfigs = emailConfigRepository.findAll();
        if (emailConfigs.isEmpty()){
            log.error("Email config not found.");
            throw new CustomException("Email configuration not found", HttpStatusCode.valueOf(404), "ERROR_NOT_FOUND");
        }

        EmailConfig emailConfig = emailConfigs.getFirst();
        return emailConfig.getSenderEmail().toLowerCase();
    }

    private void populateEmailVerifiedUsers(List<IdentityInfo> verificationSuccessList,
                                            List<User> emailVerifiedUsers,
                                            List<User> emailUnverifiedUsers){
        for (IdentityInfo identityInfo : verificationSuccessList) {
            String verifiedEmail = identityInfo.identityName().toLowerCase();
            for (User user : emailUnverifiedUsers) {
                if (user.getEmail().equalsIgnoreCase(verifiedEmail)) {
                    emailVerifiedUsers.add(user);
                }
            }
        }
    }
    
    @Scheduled(fixedRate = 60000) // Executes every 60 seconds
    private void emailVerificationLoop() {
        try {
            List<User> emailUnverifiedUsers = this.getEmailUnverifiedUsers();

            if (emailUnverifiedUsers != null && (!emailUnverifiedUsers.isEmpty())) {

                List<String> unverifiedUsersEmailList = emailUnverifiedUsers.stream()
                        .map(User::getEmail)
                        .toList();
                log.info("Unverified users : {}",unverifiedUsersEmailList.toString());
                log.info("Performing verification loop for unverified loop");
                List<IdentityInfo> verificationSuccessList = this.getVerificationSuccessList();

                List<User> emailVerifiedUsers = new ArrayList<>();

                populateEmailVerifiedUsers(verificationSuccessList, emailVerifiedUsers, emailUnverifiedUsers);

                for (User user : emailVerifiedUsers) {
                    String tempPwd = CommonUtils.generatePwd(user.getEmail().substring(0, user.getEmail().indexOf("@")));

                    String email = user.getEmail();

                    String emailText = String.format(
                            "Congratulations !!! You have been added to the MCN Orchestrator app. Your temporary password is %s%n", tempPwd);

                    String subject = "Registration successful";

                    log.info("Temporary password generated for user : {}  Temporary password : {}",user.getEmail(), tempPwd);
                    this.sendEmail(email, subject, emailText);

                    Instant tempPasswordExpDate = (Instant.now()).plus(1, ChronoUnit.DAYS);

                    Keycloak keycloak = keycloakService.keyCloakInstance();
                    UserRepresentation userRepresentations = keycloakService.getUserByEmail(keycloak, email);

                    userRepresentations.setEmailVerified(true); // setting email verified

                    userRepresentations.getAttributes().put(AppConstants.PWD_EXP_DATE_KEY, List.of(tempPasswordExpDate.toString()));

                    CredentialRepresentation passwordCredentials = new CredentialRepresentation();
                    passwordCredentials.setTemporary(true);
                    passwordCredentials.setType(org.keycloak.representations.idm.CredentialRepresentation.PASSWORD);
                    passwordCredentials.setValue(tempPwd);  // setting temporary password

                    userRepresentations.setCredentials(Collections.singletonList(passwordCredentials));

                    keycloakService.updateUser(userRepresentations, keycloak);
                }
            }
        } catch (Exception e) {
            log.error("Exception occurred while performing email verification loop");
        }
    }


    private List<User> getEmailUnverifiedUsers() {
    	String tenantId = "set tenantId";
        Keycloak keycloak = keycloakService.keyCloakInstance();
        
        List<UserRepresentation> userRepresentations = keycloakService.getUsersBySubscription(keycloak, tenantId);

        List<User> users = userRepresentations.stream()
                .map(userRep -> commonService.convertKeyCloakUser(keycloak, userRep, tenantId, keycloakService))
                .toList();

        return users.stream()
                .filter(user -> !user.isEmailVerified())
                .toList();
    }


    /**
     * implement a paginated logic
     * @return
     */
    private List<IdentityInfo> getVerificationSuccessList() {

        try {
            List<IdentityInfo> allIdentities = new ArrayList<>();

            SesV2Client sesV2Client = sesClientConfig.sesClient();

            String nextToken = null;

            do {
                ListEmailIdentitiesRequest.Builder requestBuilder = ListEmailIdentitiesRequest.builder().pageSize(300);
                if (nextToken != null) {
                    requestBuilder.nextToken(nextToken);
                }

                ListEmailIdentitiesResponse response = sesV2Client.listEmailIdentities(requestBuilder.build());

                response.emailIdentities().stream()
                        .filter(IdentityInfo::sendingEnabled)
                        .forEach(allIdentities::add);

                nextToken = response.nextToken();
            } while (nextToken != null);

            return allIdentities;

        } catch (SesV2Exception e) {
            log.error("Error fetching email identities: {}", e.awsErrorDetails().errorMessage());
            return new ArrayList<>();
        }
    }

    public boolean deleteEmailIdentity(String email) {
        try {

            SesV2Client sesV2Client = sesClientConfig.sesClient();

            DeleteEmailIdentityRequest deleteRequest = DeleteEmailIdentityRequest.builder()
                    .emailIdentity(email.toLowerCase())
                    .build();

            sesV2Client.deleteEmailIdentity(deleteRequest);
            log.info("Email identity deleted for email : {}",email);
            return true;

        } catch (SesV2Exception e) {
            log.error("Error deleting email identity: {}",e.awsErrorDetails().errorMessage());
            return false;
        }
    }

    public void sendEmailWithHtmlBody(String toEmail, String subject, String htmlBody) {
        try {

            String senderEmail = getSenderEmail();

            SesV2Client sesV2Client = sesClientConfig.sesClient();

            Content contentSubject = Content.builder()
                    .data(subject)
                    .build();

            Content contentHtml = Content.builder()
                    .data(htmlBody)
                    .build();

            Body body = Body.builder()
                    .html(contentHtml)
                    .build();

            Message message = Message.builder()
                    .subject(contentSubject)
                    .body(body)
                    .build();

            Destination destination = Destination.builder()
                    .toAddresses(toEmail.toLowerCase())
                    .build();

            SendEmailRequest sendEmailRequest = SendEmailRequest.builder()
                    .fromEmailAddress(senderEmail)
                    .destination(destination)
                    .content(EmailContent.builder().simple(message).build())
                    .build();

            SendEmailResponse response = sesV2Client.sendEmail(sendEmailRequest);

            log.info("sendEmailWithHtmlBody :: email sent. sender : {}, receiver : {}, body : {}, response : {}", senderEmail, toEmail, body, response);
        } catch (SesV2Exception e) {
            log.error("sendEmailWithHtmlBody :: error occurred : {}", e.getMessage(), e);
        } catch (Exception e){
            log.error("sendEmailWithHtmlBody :: error message : {}", e.getMessage(), e);
        }
    }

    public void sendEmail(String toEmail, String subject, String bodyText) {
        try {
            String senderEmail = getSenderEmail();

            SesV2Client sesV2Client = sesClientConfig.sesClient();

            Content contentSubject = Content.builder().data(subject).build();

            Content contentText = Content.builder().data(bodyText).build();

            Body body = Body.builder()
                    .text(contentText)
                    .build();

            Message message = Message.builder()
                    .subject(contentSubject)
                    .body(body)
                    .build();

            Destination destination = Destination.builder()
                    .toAddresses(toEmail.toLowerCase())
                    .build();

            SendEmailRequest sendEmailRequest = SendEmailRequest.builder()
                    .fromEmailAddress(senderEmail)
                    .destination(destination)
                    .content(EmailContent.builder()
                            .simple(message)
                            .build())
                    .build();

            SendEmailResponse response = sesV2Client.sendEmail(sendEmailRequest);
            log.info("Email sent to address: {} EmailRequest : {} EmailResponse: {}", toEmail,sendEmailRequest.toString() , response.toString());

        } catch (SesV2Exception e) {
            log.error("Failed to send email: " + e.awsErrorDetails().errorMessage());
        }
    }
    
    public void createCustomEmailTemplate() {
        try {
        	SesV2Client sesV2Client = sesClientConfig.sesClient();
        	boolean templateExists = isCustomTemplateExists(sesV2Client);
        	if(templateExists) {
        		return;
        	}
        	String body = "<span>Congratulations</span>&nbsp;for choosing IZO&trade; MCN. Your subscription is active now. Click on the below link to authorize your email ID and get the Login OTP to get started.";
        	String subject = "IZO™ MCN - Verify Your Email Address";
            CreateCustomVerificationEmailTemplateRequest request = CreateCustomVerificationEmailTemplateRequest.builder()
                    .templateName(emailTemplate)
                    .fromEmailAddress(getSenderEmail())
                    .templateSubject(subject)
                    .templateContent(body) 
                    .successRedirectionURL("https://aws.amazon.com/ses/verifysuccess")
                    .failureRedirectionURL("https://aws.amazon.com/ses/verifyfail")
                    .build();

            sesV2Client.createCustomVerificationEmailTemplate(request);
            log.debug("Custom Email Template Created: {}", emailTemplate);
        } catch (SesV2Exception e) {
            log.error("Error creating template: " + e.awsErrorDetails().errorMessage());
        }
    }
    
    public void deleteEmailTemplate() {
        try {
        	SesV2Client sesV2Client = sesClientConfig.sesClient();
            DeleteCustomVerificationEmailTemplateRequest request = DeleteCustomVerificationEmailTemplateRequest.builder()
                    .templateName(emailTemplate)
                    .build();

            sesV2Client.deleteCustomVerificationEmailTemplate(request);
            log.debug("Template deleted : {}", emailTemplate);

        } catch (SesV2Exception e) {
            log.error("Error deleting template: ", e);
        }
    }
    
    public boolean isCustomTemplateExists(SesV2Client sesV2Client) {
    	boolean exists = false;
    	try {
        	GetCustomVerificationEmailTemplateRequest request = GetCustomVerificationEmailTemplateRequest.builder()
                    .templateName(emailTemplate)
                    .build();

            GetCustomVerificationEmailTemplateResponse response = sesV2Client.getCustomVerificationEmailTemplate(request);

            log.debug("Template found : {} ", response.templateName());
            exists = true;

        } catch (SesV2Exception e) {
            if (e.awsErrorDetails().errorCode().equals("NotFoundException")) {
                log.debug("Template not found: {}", emailTemplate);
            } else {
            	log.error("Exception in checking template exists.", e);
            }
        }
        return exists;
    }

    public void checkAndSendEmailVerification(String emailAddress) {
        log.info("checkAndSendEmailVerification :: Entering");

        try {

            Optional<IdentityInfo> identityOpt = this.getIdentityByEmail(emailAddress);

            if (identityOpt.isEmpty()) {
                log.info("checkAndSendEmailVerification :: Email identity not found in SES for email: {}, sending verification", emailAddress);
                boolean success = sendVerificationEmail(emailAddress);
                log.info("checkAndSendEmailVerification :: Send email verification {} for email: {}", success ? "succeeded" : "failed", emailAddress);
                return;
            }

            IdentityInfo identity = identityOpt.get();
            log.info("checkAndSendEmailVerification :: IdentityInfo {}, for email: {}", identity, emailAddress);

            boolean sendingEnabled = identity.sendingEnabled();
            if (!sendingEnabled) {
                log.info("checkAndSendEmailVerification :: Sending not enabled in SES for email {}, re-sending verification", emailAddress);
                boolean success = sendVerificationEmail(emailAddress);
                log.info("checkAndSendEmailVerification :: Re-sent email verification {} for email: {}", success ? "succeeded" : "failed", emailAddress);
            } else {
                log.info("checkAndSendEmailVerification :: Verification already enabled, skipping email: {}", emailAddress);
            }

        } catch (Exception e) {
            log.error("checkAndSendEmailVerification :: Error occurred: {}", e.getMessage(), e);
        }
    }

    public boolean sendVerificationEmail(String emailAddress) {
        try {
        	SesV2Client sesV2Client = sesClientConfig.sesClient();
            SendCustomVerificationEmailRequest request = SendCustomVerificationEmailRequest.builder()
                    .emailAddress(emailAddress)
                    .templateName(emailTemplate)
                    .build();

            SendCustomVerificationEmailResponse response = sesV2Client.sendCustomVerificationEmail(request);
            log.debug("Verification Email Sent! Message ID: {}", response.messageId());
            return true;
        } catch (SesV2Exception e) {
            log.error("Error sending email: ", e);
            return false;
        }
    }
    
    @PostConstruct
    public void verifySenderEmail() {
        List<EmailConfig> emailConfigs = emailConfigRepository.findAll();
        if (emailConfigs.isEmpty()) {
            log.info("Email config not found while verifying sender email");
            return;
        }
        EmailConfig emailConfig = emailConfigs.get(0);
        String senderEmail = emailConfig.getSenderEmail();
        log.info("Checking sender email identity verification status");
        boolean verified = this.isEmailVerified(senderEmail);
        if (verified){
            log.info("Sender email is already verified. Skipping sender email verification");
            return;
        }
        log.info("Verifying sender email : {}", senderEmail);
        this.sendVerificationEmail(senderEmail);
    }

    public boolean isEmailVerified (String email){
        try {

            SesV2Client sesV2Client = sesClientConfig.sesClient();

            GetEmailIdentityRequest request = GetEmailIdentityRequest.builder()
                    .emailIdentity(email)
                    .build();

            log.info("Checking email identity verification status for email : {}",email);
            GetEmailIdentityResponse response = sesV2Client.getEmailIdentity(request);
            log.info("Checking Email identity verification for email : {} , response : {}",email,response.toString());
            return response.verifiedForSendingStatus();
        } catch (Exception e) {
            log.error("Error occurred while checking email identity verification status for email: {}. Error: {}", email, e.getMessage(), e);
            return false;
        }
    }

    private Optional<IdentityInfo> getIdentityByEmail(String email) {
        log.info("getIdentityByEmail :: Entering for email: {}", email);
        try {
            SesV2Client sesV2Client = sesClientConfig.sesClient();

            GetEmailIdentityRequest request = GetEmailIdentityRequest.builder()
                    .emailIdentity(email)
                    .build();

            GetEmailIdentityResponse response = sesV2Client.getEmailIdentity(request);

            IdentityInfo identityInfo = IdentityInfo.builder()
                    .identityType(response.identityTypeAsString())
                    .sendingEnabled(response.verifiedForSendingStatus())
                    .identityName(email)
                    .verificationStatus(response.verificationStatus())
                    .build();

            log.info("getIdentityByEmail :: Successfully fetched identity for email: {}, Response : {}", email, response.toString());

            return Optional.of(identityInfo);

        } catch (SesV2Exception e) {
            log.error("getIdentityByEmail :: Error fetching identity for email {}: {}", email, e.awsErrorDetails().errorMessage(), e);
            return Optional.empty();
        } catch (Exception e) {
            log.error("getIdentityByEmail :: Error occurred {}", e.getMessage(), e);
            return Optional.empty();
        }
    }

}

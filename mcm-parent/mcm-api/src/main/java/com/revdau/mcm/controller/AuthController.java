
package com.revdau.mcm.controller;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.representations.AccessTokenResponse;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import com.revdau.mcm.controller.constants.AppConstants;
import com.revdau.mcm.controller.dto.ApiResponseWrapper;
import com.revdau.mcm.controller.dto.ChangePwdRequest;
import com.revdau.mcm.controller.dto.ChangePwdResponse;
import com.revdau.mcm.controller.dto.CommonUtils;
import com.revdau.mcm.controller.dto.ErrorResponseWrapper;
import com.revdau.mcm.controller.dto.LoginRequest;
import com.revdau.mcm.controller.dto.LoginResponse;
import com.revdau.mcm.controller.dto.ReVerifyRequest;
import com.revdau.mcm.controller.dto.RefreshTokenRequest;
import com.revdau.mcm.controller.dto.RefreshTokenResponse;
import com.revdau.mcm.controller.dto.ResetPwdRequest;
import com.revdau.mcm.controller.dto.ResetPwdResponse;
import com.revdau.mcm.controller.dto.UserSessionInfo;
import com.revdau.mcm.domain.User;
import com.revdau.mcm.enums.StatusType;
import com.revdau.mcm.exceptions.CustomException;
import com.revdau.mcm.exceptions.NotFoundException;
import com.revdau.mcm.service.CommonService;
import com.revdau.mcm.service.EmailConfigService;
import com.revdau.mcm.service.UserService;
import com.revdau.mcm.service.jwt.JwtService;
import com.revdau.mcm.service.jwt.KeycloakService;

import io.micrometer.common.util.StringUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

@Controller
@RequestMapping(path = "/auth", produces = MediaType.APPLICATION_JSON_VALUE)
@Log4j2
@ApiResponse(responseCode = "401", content = @Content(schema = @Schema(implementation = ErrorResponseWrapper.class)))
@ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = ErrorResponseWrapper.class)))
@ApiResponse(responseCode = "500", content = @Content(schema = @Schema(implementation = ErrorResponseWrapper.class)))
@RequiredArgsConstructor
public class AuthController {

    private final JwtService jwtService;

    private final CommonService commonService;

    private final KeycloakService keycloakService;

    @Value("${keycloak.admin.username}")
    private String keyCloakAdminUsername;

    @Value("${keycloak.admin.password}")
    private String keyCloakAdminPassword;

    @Value("${keycloak.realm}")
    private String realm;

    private final EmailConfigService emailConfigService;

    private final UserService userService;

    @Operation(summary = "Reset password")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = LoginResponse.class)))
    @PostMapping(value = "/resetPwd")
    public ResponseEntity<ApiResponseWrapper<ResetPwdResponse>> resetPwd(@Valid @RequestBody ResetPwdRequest request) {
        String email = request.getEmail();
        log.info("Entering Reset password for user: {}", email);

        String randomPwd = CommonUtils.generatePwd(email.substring(0, email.indexOf("@")));
        Instant expiryDate = Instant.now().plus(AppConstants.TEMP_PWD_EXP_DAYS, ChronoUnit.DAYS);


        Keycloak keycloak = keycloakService.keyCloakInstance(keyCloakAdminUsername, keyCloakAdminPassword);
        UserRepresentation ur = keycloakService.getUserByEmail(keycloak,email);

        if (ur == null) {
            throw new NotFoundException("No user found with email: " + email);
        }

        if (!ur.isEmailVerified()) {
            return ApiResponseWrapper.populateHttpErrorResponse(
                    "ERROR_EMAIL_NOT_VERIFIED", "Email is not verified", HttpStatus.BAD_REQUEST
            );
        }

        if (ur.getAttributes() != null && ur.getAttributes().containsKey(AppConstants.STATUS_TYPE_KEY)) {
            List<String> statusTypeList = ur.getAttributes().get(AppConstants.STATUS_TYPE_KEY);
            if (statusTypeList != null && !statusTypeList.isEmpty()) {
                try {
                    StatusType statusType = StatusType.valueOf(statusTypeList.get(0).toUpperCase());

                    if ((statusType.equals(StatusType.DISABLED))){
                        String statusMessage = "Your application access has been disabled! Please contact the administrator for further assistance";
                        return ApiResponseWrapper.populateHttpErrorResponse(
                                "ERROR_USER_STATUS", statusMessage, HttpStatus.BAD_REQUEST
                        );
                    }

                    if (StatusType.DELETED.equals(statusType) ||
                            StatusType.INACTIVE.equals(statusType)) {
                        String statusMsg = statusType.name().toLowerCase();
                        return ApiResponseWrapper.populateHttpErrorResponse(
                                "ERROR_USER_STATUS", "User is " + statusMsg, HttpStatus.BAD_REQUEST
                        );
                    }
                } catch (IllegalArgumentException e) {
                    return ApiResponseWrapper.populateHttpErrorResponse(
                            "ERROR_INVALID_STATUS", "Invalid status type: " + statusTypeList.get(0), HttpStatus.BAD_REQUEST
                    );
                }
            }
        }

        ur = keycloakService.updatePwdInKeycloak(keycloak, email, expiryDate, randomPwd, true);

        keycloakService.updateUser(ur, keycloak);

        String emailBody = "Your temporary password is: " + randomPwd +
                "\nThis password will expire after 24 hours.";
        emailConfigService.sendEmail(email, "Temporary password", emailBody);

        log.info("Temporary password generated and sent to user: {}", email);
        ResetPwdResponse response = ResetPwdResponse.builder()
                .message("Temporary password sent to the registered email address. Please login again.")
                .build();

        return ApiResponseWrapper.populateHttpResponse(response);
    }

    @Operation(summary = "Change password")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = LoginResponse.class)))
    @PostMapping(value = "/changePwd")
    public ResponseEntity<ApiResponseWrapper<ChangePwdResponse>> changePwd(@Valid @RequestBody ChangePwdRequest request) {
        String email = request.getEmail();
        String pwd = request.getNewPassword();

        if (pwd.equals(request.getOldPassword())){
            return ApiResponseWrapper.populateHttpErrorResponse(AppConstants.ERROR_CODE_CHANGE_PWD, "Old and new password should not be same");
        }

        boolean emailVerified = false;
        Instant pwdExpiryDt = null;

        //Validate the credentials
        boolean isValidCredentials = keycloakService.isValidCredentials(email, request.getOldPassword());

        if(!isValidCredentials) {
            return ApiResponseWrapper.populateHttpErrorResponse(AppConstants.ERROR_CODE_UNAUTHORIZED, "Old password is incorrect");
        }

        Keycloak keycloak = keycloakService.keyCloakInstance(keyCloakAdminUsername, keyCloakAdminPassword);
        UserRepresentation ur = keycloakService.getUserByEmail(keycloak, email);
        if(ur == null) {
            return ApiResponseWrapper.populateHttpErrorResponse(AppConstants.ERROR_LOGIN, "User not found with email : " + email);
        }
        emailVerified = ur.isEmailVerified();

        if (!emailVerified) {
            return ApiResponseWrapper.populateHttpErrorResponse("INFO_EMAIL_VERIFY", "Email is not verified");
        }

        String statusTypeStr = keycloakService.getCustomAttribute(ur, AppConstants.STATUS_TYPE_KEY);

        if (statusTypeStr != null && (!statusTypeStr.isBlank())){
            StatusType usersStatusType = StatusType.valueOf(statusTypeStr.toUpperCase());

            if ((usersStatusType.equals(StatusType.DISABLED))){
                String statusMessage = "Your application access has been disabled! Please contact the administrator for further assistance";
                return ApiResponseWrapper.populateHttpErrorResponse(
                        "ERROR_USER_STATUS", statusMessage, HttpStatus.BAD_REQUEST
                );
            }
        } else {
            log.error("Status type not fount for user : {} ",email);
            return ApiResponseWrapper.populateHttpErrorResponse(
                    "ERROR_USER_STATUS", "User's status type not found", HttpStatus.INTERNAL_SERVER_ERROR
            );
        }

        String pwdExpiryStr = keycloakService.getCustomAttribute(ur, AppConstants.PWD_EXP_DATE_KEY);
        pwdExpiryDt = StringUtils.isNotBlank(pwdExpiryStr) ? Instant.parse(pwdExpiryStr) : null;

        if (pwdExpiryDt != null && Instant.now().compareTo(pwdExpiryDt) > 0) {
            return ApiResponseWrapper.populateHttpErrorResponse("INFO_PWD_EXPIRED", "Temporary password is expired, Please reset the password again");
        }
        ur = keycloakService.updatePwdInKeycloak(keycloak, email, null, pwd, false);

        if (ur.getAttributes() != null && ur.getAttributes().containsKey(AppConstants.STATUS_TYPE_KEY)) {
            List<String> statusTypeList = ur.getAttributes().get(AppConstants.STATUS_TYPE_KEY);
            String statusType = (statusTypeList != null && !statusTypeList.isEmpty())
                    ? StatusType.ACTIVE.toString()
                    : null;

            ur.getAttributes().put(AppConstants.STATUS_TYPE_KEY, List.of(statusType));
        }
        keycloakService.updateUser(ur, keycloak);

        ChangePwdResponse response = ChangePwdResponse.builder()
                .message("Change password successful. Please login again")
                .build();
        return ApiResponseWrapper.populateHttpResponse(response);
    }

    @Operation(summary = "Authenticate user and return token")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = LoginResponse.class)))
    @PostMapping(value = "/login")
    public ResponseEntity<ApiResponseWrapper<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        String email = request.getEmail();
        LoginResponse loginResponse = null;
        User user = null;

        boolean valid = keycloakService.isValidCredentials(request.getEmail(), request.getPassword());
        if (!valid){
            return ApiResponseWrapper.populateHttpErrorResponse(AppConstants.ERROR_LOGIN, "Invalid Credentials!", HttpStatus.FORBIDDEN);
        }

        Keycloak keycloak = keycloakService.keyCloakInstance(keyCloakAdminUsername, keyCloakAdminPassword);
        UserRepresentation ur = keycloakService.getUserByEmail(keycloak, email);
        if(ur == null) {
            return ApiResponseWrapper.populateHttpErrorResponse(AppConstants.ERROR_LOGIN, "User not found with email : " + email);
        }
        user = commonService.convertKeyCloakUser(keycloak, ur, email, keycloakService);
        
        if (user == null) {
            log.error("User {} not found in MCN DB/keycloak.", email);
            return ApiResponseWrapper.populateHttpErrorResponse(AppConstants.ERROR_LOGIN, "User not found with email : " + email);
        }
        
        RealmResource realmResource = keycloak.realm(realm);

        UserResource userResource = realmResource.users().get(user.getId());

        userService.refreshUserInKeycloak(email, userResource, ur);

        email = user.getEmail(); //Replace email with user record email to make it work for case insensitive email search

        StatusType userStatusType = user.getStatusType();

        if ((userStatusType.equals(StatusType.DISABLED))){
            String statusMessage = "Your application access has been disabled! Please contact the administrator for further assistance";
            return ApiResponseWrapper.populateHttpErrorResponse(
                    "ERROR_USER_STATUS", statusMessage, HttpStatus.BAD_REQUEST
            );
        }

        if (StatusType.DELETED.equals(userStatusType) ||
                StatusType.INACTIVE.equals(userStatusType)) {
            String errorCode = "INFO_USER_" + userStatusType.toString().toUpperCase();
            return ApiResponseWrapper.populateHttpErrorResponse(errorCode, "User is " + userStatusType.toString().toLowerCase(), HttpStatus.BAD_REQUEST);
        }


        //If first login then force to change the password
        boolean changePwdNeeded = user.isChangePwdNeeded();

        if (changePwdNeeded) {
            ResponseEntity<ApiResponseWrapper<LoginResponse>> response = null;
            if ((user.getPwdExpiryDate() != null) && (Instant.now().compareTo(user.getPwdExpiryDate()) > 0)) {
                response = ApiResponseWrapper.populateHttpErrorResponse("INFO_PWD_EXPIRED", "Temporay password is expired, Please reset the password again");

            } else {
                response = ApiResponseWrapper.populateHttpErrorResponse("INFO_PWD_CHANGE", "Password Change is required. Please Use Change Password functionality.");
            }
            return response;
        } else {
            boolean verified = user.isEmailVerified();
            if(!verified) {
                return ApiResponseWrapper.populateHttpErrorResponse("ERROR_EMAIL_NOT_VERIFIED", "Email is not verified",HttpStatus.BAD_REQUEST);
            }

            loginResponse = populateLoginResponse(email, request.getPassword());

            //Update lastLogged in on successful login
            userService.updateLastLoggedIn(user);
        }
        return ApiResponseWrapper.populateHttpResponse(loginResponse);
    }


    @Operation(summary = "Refresh Expired JWT Token")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = RefreshTokenResponse.class)))
    @PostMapping(value = "/refreshToken")
    public ResponseEntity<ApiResponseWrapper<RefreshTokenResponse>> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        String refreshToken = request.getRefreshToken();

        AccessTokenResponse response = keycloakService.refreshToken(refreshToken);
        return ApiResponseWrapper.populateHttpResponse(RefreshTokenResponse.builder().token(response.getToken())
                .refreshToken(response.getRefreshToken()).build());
    }

    @Operation(summary = "Resend SES Verification Link")
    @ApiResponse(responseCode = "200")
    @PostMapping(value = "/reVerify")
    public ResponseEntity<ApiResponseWrapper<String>> reSendVerificationLink(@RequestBody ReVerifyRequest request) {

        String email = request.getEmail();

        Keycloak keycloak = keycloakService.keyCloakInstance(keyCloakAdminUsername, keyCloakAdminPassword);
        UserRepresentation ur = keycloakService.getUserByEmail(keycloak, email);
        if(ur == null) {
            return ApiResponseWrapper.populateHttpErrorResponse("NOT_FOUND", "User not found with email : " + email);
        }

        boolean verified = ur.isEmailVerified();
        if(verified) {
            return ApiResponseWrapper.populateHttpErrorResponse("ERROR_EMAIL_VERIFIED", "Email is already verified",HttpStatus.BAD_REQUEST);
        }

        List<String> listOfTenantId = ur.getAttributes().get(AppConstants.TENANT_ID_KEY);
        if (listOfTenantId.isEmpty()){
            log.error("Tenant ID not found while reverification of user : "+email);
            return ApiResponseWrapper.populateHttpErrorResponse("ERROR_NOT_FOUND", "TenantId not found for email : "+email,HttpStatus.INTERNAL_SERVER_ERROR);
        }

        String tenantId = listOfTenantId.getFirst();
        User user = commonService.convertKeyCloakUser(keycloak,ur,tenantId,keycloakService);
        StatusType usersStatusType = user.getStatusType();

        if ((usersStatusType.equals(StatusType.DISABLED))){
            String statusMessage = "Your application access has been disabled! Please contact the administrator for further assistance";
            return ApiResponseWrapper.populateHttpErrorResponse(
                    "ERROR_USER_STATUS", statusMessage, HttpStatus.BAD_REQUEST
            );
        }

        if (StatusType.DELETED.equals(usersStatusType) ||
                StatusType.INACTIVE.equals(usersStatusType)) {
            String statusMsg = usersStatusType.name().toLowerCase();
            return ApiResponseWrapper.populateHttpErrorResponse("ERROR_USER_STATUS", "User is " + statusMsg, HttpStatus.BAD_REQUEST);
        }

        emailConfigService.checkAndSendEmailVerification(ur.getEmail());

        ur.setEmailVerified(false);
        keycloakService.updateUser(ur,keycloak);

        log.info("Re-verification has sent to email : {}",ur.getEmail());

        return ApiResponseWrapper.populateHttpResponse("Verification link has successfully sent");
    }

    private LoginResponse populateLoginResponse(String email, String pwd) {

        String token = jwtService.generateToken(email, pwd);

        if (token == null){
            throw new CustomException("Error while token generation", HttpStatusCode.valueOf(500), "ERROR_TOKEN_GEN");
        }

        AccessTokenResponse response = commonService.deserialize(token, AccessTokenResponse.class);
        String refreshToken = response.getRefreshToken();
        token = response.getToken();//Replace actual token here
    

        UserSessionInfo sessionInfo = jwtService.getSessionInfo(token);
        return LoginResponse.builder().email(email)
                .sessionId(sessionInfo.getSessionId()).token(token)
                .refreshToken(refreshToken)
                //.userType(sessionInfo.getUserType().name())
                .build();
    }
}
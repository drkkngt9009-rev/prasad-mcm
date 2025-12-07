package com.revdau.mcm.controller;

import com.revdau.mcm.controller.dto.ApiResponseWrapper;
import com.revdau.mcm.controller.dto.ErrorResponseWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@ApiResponse(responseCode = "401", content = @Content(schema = @Schema(implementation = ErrorResponseWrapper.class)))
@ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = ErrorResponseWrapper.class)))
@ApiResponse(responseCode = "500", content = @Content(schema = @Schema(implementation = ErrorResponseWrapper.class)))
public interface AbstractCrudController<I, O> {


    @Operation(summary = "get all")
    @ApiResponse(responseCode = "200")
    @GetMapping("/all")
    public ResponseEntity<ApiResponseWrapper<Iterable<O>>> getAll(@RequestHeader(required = true, name = "Authorization") String authorization);


    @Operation(summary = "get by id")
    @ApiResponse(responseCode = "200")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseWrapper<O>> getById(@PathVariable(name = "id") String id, @RequestHeader(required = true, name = "Authorization") String authorization);

    @Operation(summary = "create")
    @ApiResponse(responseCode = "201")
    @PostMapping("")
    public ResponseEntity<ApiResponseWrapper<O>> create(@Valid @RequestBody I entity , @RequestHeader(required = true, name = "Authorization") String authorization);
   
    @Operation(summary = "Update")
	@ApiResponse(responseCode = "200")
	@PutMapping("/{id}")
	public ResponseEntity<ApiResponseWrapper<O>> update(@PathVariable(name = "id") String id, @Valid @RequestBody I entity,
			@RequestHeader(required = true, name = "Authorization") String authorization);
    
    @Operation(summary = "delete")
    @ApiResponse(responseCode = "200")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable(name = "id") String id, @RequestHeader(required = true, name = "Authorization") String authorization);
}

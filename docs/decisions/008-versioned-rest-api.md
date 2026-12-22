# ADR-008: Versioned REST API

## Status

Accepted — 2026-12-22

## Context

The Angular frontend requires a stable communication
contract with the backend application.

## Decision

Expose a JSON-based REST API under /api/v1.

Use dedicated request and response DTOs.

Use RFC 9457 Problem Details for error responses.

## Rationale

- Clear frontend and backend separation.
- Explicit communication contracts.
- Consistent validation and error handling.
- Support for future API evolution.

## Consequences

API mapping and validation require dedicated components.

Breaking contract changes may require a new API version.

API implementation is deferred until v0.4.0.

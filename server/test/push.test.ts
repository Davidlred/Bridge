import { describe, expect, it } from 'vitest';
import { apnsTokenGone, fcmTokenGone } from '../src/push.js';

describe('push tokens are forgotten only when the token itself is bad', () => {
  it('FCM', () => {
    expect(fcmTokenGone(404, '{"error":{"status":"NOT_FOUND","details":[{"errorCode":"UNREGISTERED"}]}}')).toBe(true);
    expect(fcmTokenGone(400, '{"error":{"message":"The registration token is not a valid FCM registration token"}}')).toBe(true);
    // A wrong project id or a bad payload: keep everyone's tokens.
    expect(fcmTokenGone(404, '{"error":{"status":"NOT_FOUND","message":"Requested entity was not found."}}')).toBe(false);
    expect(fcmTokenGone(400, '{"error":{"message":"Invalid JSON payload received."}}')).toBe(false);
    expect(fcmTokenGone(403, '{"error":{"details":[{"errorCode":"SENDER_ID_MISMATCH"}]}}')).toBe(false);
    expect(fcmTokenGone(500, '')).toBe(false);
  });
  it('APNs', () => {
    expect(apnsTokenGone(410, '{"reason":"Unregistered"}')).toBe(true);
    expect(apnsTokenGone(400, '{"reason":"BadDeviceToken"}')).toBe(true);
    // A wrong bundle id or key: keep the tokens.
    expect(apnsTokenGone(400, '{"reason":"BadTopic"}')).toBe(false);
    expect(apnsTokenGone(403, '{"reason":"InvalidProviderToken"}')).toBe(false);
    expect(apnsTokenGone(500, '')).toBe(false);
  });
});

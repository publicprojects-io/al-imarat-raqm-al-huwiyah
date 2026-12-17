/**
 * # Emirates ID Number — United Arab Emirates
 *
 * Validate the Emirates ID Number of United Arab Emirates (رقم الهوية (Raqm Al-Huwiyah)).
 *
 * Fifteen digits, written 784-YYYY-NNNNNNN-C: 784 (the country's ISO numeric code), four digits
 * that are usually but not always the year of birth, a seven-digit serial and a check digit.
 * Vendors document a Luhn check over the fifteen digits; the issuer does not publish it, so treat a
 * failure as a warning.
 *
 * **Where to find it:** Printed on the Emirates ID card issued by the Federal Authority for
 * Identity, Citizenship, Customs and Port Security (ICP), and used as the patient identifier in UAE
 * health records.
 *
 * | | |
 * |---|---|
 * | Country | United Arab Emirates (الإمارات العربية المتحدة (Al-Imārāt Al-ʿArabiyya Al-Muttaḥida)), ISO 3166 code `AE` |
 * | Identifier | Emirates ID Number |
 * | Native name | رقم الهوية (Raqm Al-Huwiyah) |
 * | Check digit | yes, verified by this package |
 *
 * ## Format
 *
 * Fifteen digits, written 784-YYYY-NNNNNNN-C: 784 (the country's ISO numeric code), four digits
 * that are usually but not always the year of birth, a seven-digit serial and a check digit.
 * Vendors document a Luhn check over the fifteen digits; the issuer does not publish it, so treat a
 * failure as a warning.
 *
 * ## Validation rules
 *
 * Fifteen digits beginning 784 (the country code) and a Luhn check. The issuer does not publish the
 * check; vendors document it, so a checksum failure deserves a second look.
 *
 * The rules are tried in order and the first one broken is reported:
 *
 * - `"Characters"`: a character outside the identifier's alphabet, such as a letter where only digits belong, a lower-case letter, or a symbol.
 * - `"Length"`: too few or too many characters once separators are removed.
 * - `"Structure"`: a rule of the scheme is broken, such as an unassigned prefix, a reserved block, a region code that does not exist, or a serial that is never issued.
 * - `"Checksum"`: the check digit or check letter does not match the rest of the number, which usually means a typing mistake.
 *
 * Nothing is repaired: a value is never trimmed to length, padded, re-cased or guessed. A value
 * that passes is well formed; it does not prove that the identifier was issued.
 *
 * ## Example
 *
 * ```js
 * import { validate, AlImaratRaqmAlHuwiyah } from "@publicprojects/al-imarat-raqm-al-huwiyah-with-javascript";
 *
 * validate("784-1980-1234567-8"); // { valid: true }
 * AlImaratRaqmAlHuwiyah.parse("784-1980-1234567-8").value; // "784198012345678"
 * ```
 *
 * This package is the JavaScript twin of the Rust crate `al-imarat-raqm-al-huwiyah`: same rules,
 * same error
 * kinds, same worked examples. The contract is in `spec/index.md`.
 *
 * @packageDocumentation
 */

/**
 * The rule an identifier broke. The kinds are the same in every identifier package of this
 * family, and match the Rust crates' `Error` variants.
 */
export type ErrorKind = "Characters" | "Length" | "Checksum" | "Date" | "Structure";

/** The result of {@link validate}: valid, or invalid with the first rule broken. */
export type ValidationResult =
    | { readonly valid: true }
    | { readonly valid: false; readonly error: ErrorKind };

/**
 * A short lower-case description of each {@link ErrorKind}, the same text as the Rust crate's
 * `Display`. It never contains any part of the input.
 */
export declare const ERROR_MESSAGES: {
    readonly Characters: "characters that cannot appear in this identifier";
    readonly Length: "the wrong number of characters";
    readonly Checksum: "the check digit or check letter does not match";
    readonly Date: "an embedded date that is not a real calendar date";
    readonly Structure: "a structural rule of the scheme is broken";
};

/**
 * Thrown by {@link AlImaratRaqmAlHuwiyah.parse} for a value that {@link validate} rejects. Its `kind` names
 * the rule broken and its `message` is {@link ERROR_MESSAGES}`[kind]`; neither contains any
 * part of the input, so it is safe to log.
 */
export declare class IdentifierError extends Error {
    /** The rule the value broke. */
    readonly kind: ErrorKind;
    /** @param kind - The rule the value broke. */
    constructor(kind: ErrorKind);
}

/**
 * Validates a Emirates ID Number (United Arab Emirates): `{ valid: true }`, or
 * `{ valid: false, error }` naming the first rule broken.
 *
 * @param value - The identifier as typed or stored, with or without separators.
 * @throws TypeError when `value` is not a string.
 *
 * @example
 * ```ts
 * validate("784-1980-1234567-8"); // { valid: true }
 * validate("§84-1980-1234567-8"); // { valid: false, error: "Characters" }
 * ```
 */
export declare function validate(value: string): ValidationResult;

/**
 * True when {@link validate} accepts the identifier.
 *
 * @param value - The identifier as typed or stored.
 * @throws TypeError when `value` is not a string.
 */
export declare function isValid(value: string): boolean;

/**
 * The identifier with its separators (space, dot, dash, slash) removed; nothing else is touched.
 *
 * @param value - The identifier as typed or stored.
 * @throws TypeError when `value` is not a string.
 *
 * @example
 * ```ts
 * compact("784-1980-1234567-8"); // "784198012345678"
 * ```
 */
export declare function compact(value: string): string;

/**
 * A Emirates ID Number (United Arab Emirates) that has passed {@link validate}, held in its
 * {@link compact} form. Make one with {@link AlImaratRaqmAlHuwiyah.parse} or {@link AlImaratRaqmAlHuwiyah.tryParse}.
 */
export declare class AlImaratRaqmAlHuwiyah {
    #private;
    private constructor();
    /**
     * Validates the identifier and keeps its {@link compact} form.
     *
     * @throws {@link IdentifierError} naming the first rule broken.
     * @throws TypeError when `value` is not a string.
     */
    static parse(value: string): AlImaratRaqmAlHuwiyah;
    /**
     * Like {@link AlImaratRaqmAlHuwiyah.parse}, but returns `undefined` instead of throwing for an
     * invalid value.
     *
     * @throws TypeError when `value` is not a string.
     */
    static tryParse(value: string): AlImaratRaqmAlHuwiyah | undefined;
    /** The identifier in its {@link compact} form. */
    get value(): string;
    /** True when both hold the same identifier (compared in {@link compact} form). */
    equals(other: unknown): boolean;
    /** The {@link compact} form, without separators. */
    toString(): string;
    /** The {@link compact} form, so `JSON.stringify` writes the identifier as a string. */
    toJSON(): string;
}

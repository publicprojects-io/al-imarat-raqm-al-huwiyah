import { describe, expect, test } from "vitest";

import { compact, ERROR_MESSAGES, IdentifierError, isValid, validate, AlImaratRaqmAlHuwiyah, type ValidationResult } from "../src/index.js";

/** Every worked example in spec/index.md, with its documented result. */
const WORKED: ReadonlyArray<readonly [string, ValidationResult]> = [
    ["784-1980-1234567-8", { valid: true }],
    ["78419851234567", { valid: false, error: "Length" }],
    ["78419851234567x", { valid: false, error: "Characters" }],
    ["084198012345678", { valid: false, error: "Structure" }],
    ["784098012345678", { valid: false, error: "Checksum" }],
    ["§84-1980-1234567-8", { valid: false, error: "Characters" }],
];

describe("@publicprojects/al-imarat-raqm-al-huwiyah-with-typescript", () => {
    test("the documented example is valid, and every constructor agrees with validate", () => {
        expect(validate("784-1980-1234567-8")).toEqual({ valid: true });
        expect(isValid("784-1980-1234567-8")).toBe(true);
        const id = AlImaratRaqmAlHuwiyah.parse("784-1980-1234567-8");
        expect(id.value).toBe(compact("784-1980-1234567-8"));
        expect(id.value).toBe("784198012345678");
        expect(String(id)).toBe(id.value);
        expect(JSON.parse(JSON.stringify(id))).toBe(id.value);
        expect(AlImaratRaqmAlHuwiyah.tryParse("784-1980-1234567-8")?.equals(id)).toBe(true);
        expect(id.equals(id)).toBe(true);
        expect(id.equals(AlImaratRaqmAlHuwiyah.parse(compact("784-1980-1234567-8")))).toBe(true);
        expect(id.equals(null)).toBe(false);
        expect(id.equals(undefined)).toBe(false);
        expect(id.equals(id.value)).toBe(false);
        expect(id.equals({})).toBe(false);
    });

    test.each(WORKED)("worked example %j", (value, expected) => {
        expect(validate(value)).toEqual(expected);
        expect(isValid(value)).toBe(expected.valid);
        if (expected.valid) {
            expect(AlImaratRaqmAlHuwiyah.parse(value).value).toBe(compact(value));
        } else {
            expect(() => AlImaratRaqmAlHuwiyah.parse(value)).toThrow(IdentifierError);
            try {
                AlImaratRaqmAlHuwiyah.parse(value);
            } catch (error) {
                expect((error as IdentifierError).kind).toBe(expected.error);
            }
            expect(AlImaratRaqmAlHuwiyah.tryParse(value)).toBeUndefined();
        }
    });

    test("compact is idempotent, and validating a value or its compact form agrees", () => {
        for (const [value] of WORKED) {
            const once = compact(value);
            expect(compact(once)).toBe(once);
            expect(validate(once)).toEqual(validate(value));
        }
    });

    test("validation is total: no string throws", () => {
        const example = [..."784-1980-1234567-8"];
        for (let i = 0; i < example.length; i++) {
            for (const replacement of ["é", "€", "𝟘", "\u0000", "a", "Z", "-", " "]) {
                const chars = [...example];
                chars[i] = replacement;
                expect(() => validate(chars.join(""))).not.toThrow();
                expect(() => compact(chars.join(""))).not.toThrow();
            }
        }
        for (let i = 0; i + 1 < example.length; i++) {
            for (const replacement of ["é", "ß", "Ñ"]) {
                const chars = [...example];
                chars.splice(i, 2, replacement);
                expect(() => validate(chars.join(""))).not.toThrow();
            }
        }
        for (let n = 0; n < 40; n++) {
            for (const c of ["0", "9", "A", "é", "€", "§"]) {
                expect(() => validate(c.repeat(n))).not.toThrow();
            }
        }
        expect(() => validate("\ud800" + "784-1980-1234567-8")).not.toThrow();
    });

    test("errors name the rule and never echo the input", () => {
        const result = validate("§84-1980-1234567-8");
        expect(result).toEqual({ valid: false, error: "Characters" });
        expect(() => AlImaratRaqmAlHuwiyah.parse("§84-1980-1234567-8")).toThrow(IdentifierError);
        try {
            AlImaratRaqmAlHuwiyah.parse("§84-1980-1234567-8");
        } catch (error) {
            expect(error).toBeInstanceOf(IdentifierError);
            expect((error as IdentifierError).kind).toBe("Characters");
            expect((error as IdentifierError).message).toBe(ERROR_MESSAGES.Characters);
            expect((error as IdentifierError).message).not.toContain("§");
        }
        expect(AlImaratRaqmAlHuwiyah.tryParse("§84-1980-1234567-8")).toBeUndefined();
        expect(ERROR_MESSAGES.Checksum).toBe("the check digit or check letter does not match");
        expect(Object.isFrozen(ERROR_MESSAGES)).toBe(true);
    });

    test("a value that is not a string is a programming error", () => {
        expect(() => validate(42 as unknown as string)).toThrow(/^validate:/);
        expect(() => isValid(42 as unknown as string)).toThrow(/^isValid:/);
        expect(() => compact(null as unknown as string)).toThrow(/^compact:/);
        expect(() => AlImaratRaqmAlHuwiyah.parse(undefined as unknown as string)).toThrow(/^AlImaratRaqmAlHuwiyah\.parse:/);
        expect(() => AlImaratRaqmAlHuwiyah.tryParse(undefined as unknown as string)).toThrow(/^AlImaratRaqmAlHuwiyah\.tryParse:/);
    });
});

describe("@publicprojects/al-imarat-raqm-al-huwiyah-with-typescript: scheme-specific cases", () => {
    test("covers worked cases", () => {
        expect(validate("084198012345678")).toEqual({ valid: false, error: "Structure" });
        expect(validate("784098012345678")).toEqual({ valid: false, error: "Checksum" });
    });
});

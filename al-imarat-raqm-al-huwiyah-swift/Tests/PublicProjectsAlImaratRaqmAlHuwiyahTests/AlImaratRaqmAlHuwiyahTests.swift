import Foundation
import XCTest
import PublicProjectsAlImaratRaqmAlHuwiyah

final class AlImaratRaqmAlHuwiyahTests: XCTestCase {
    /// Every worked example in spec/index.md, with its documented result (nil when valid).
    let worked: [(String, ErrorKind?)] = [
        ("784-1980-1234567-8", nil),
        ("78419851234567", .length),
        ("78419851234567x", .characters),
        ("084198012345678", .structure),
        ("784098012345678", .checksum),
        ("§84-1980-1234567-8", .characters),
    ]

    /// Asserts the result of `validate` for one value; nil means valid.
    func expect(_ value: String, _ want: ErrorKind?, file: StaticString = #filePath, line: UInt = #line) {
        XCTAssertEqual(AlImaratRaqmAlHuwiyah.validate(value), want, "validate(\(value.debugDescription))", file: file, line: line)
    }

    /// Asserts that two strings have the same UTF-8 bytes (String == would allow canonical
    /// equivalents).
    func sameBytes(_ a: String, _ b: String, file: StaticString = #filePath, line: UInt = #line) {
        XCTAssertEqual(Array(a.utf8), Array(b.utf8), "\(a.debugDescription) != \(b.debugDescription)", file: file, line: line)
    }

    func testExampleIsValidAndEveryConstructorAgrees() throws {
        expect("784-1980-1234567-8", nil)
        XCTAssertTrue(AlImaratRaqmAlHuwiyah.isValid("784-1980-1234567-8"))
        let id = try AlImaratRaqmAlHuwiyah.parse("784-1980-1234567-8")
        sameBytes(id.value, AlImaratRaqmAlHuwiyah.compact("784-1980-1234567-8"))
        sameBytes(id.value, "784198012345678")
        sameBytes(id.description, id.value)
        XCTAssertEqual(AlImaratRaqmAlHuwiyah("784-1980-1234567-8"), id)
        XCTAssertEqual(AlImaratRaqmAlHuwiyah(id.description), id)
        XCTAssertEqual(try AlImaratRaqmAlHuwiyah.parse(AlImaratRaqmAlHuwiyah.compact("784-1980-1234567-8")), id, "two spellings of one identifier differ")
        XCTAssertEqual(Set([id, try AlImaratRaqmAlHuwiyah.parse(AlImaratRaqmAlHuwiyah.compact("784-1980-1234567-8"))]).count, 1)
        XCTAssertFalse(id < id)
        let data = try JSONEncoder().encode([id])
        let encoder = JSONEncoder()
        encoder.outputFormatting = .withoutEscapingSlashes
        XCTAssertEqual(String(decoding: try encoder.encode([id]), as: UTF8.self), "[\"784198012345678\"]")
        XCTAssertEqual(try JSONDecoder().decode([AlImaratRaqmAlHuwiyah].self, from: data), [id])
        XCTAssertThrowsError(try JSONDecoder().decode([AlImaratRaqmAlHuwiyah].self, from: Data("[\"§84-1980-1234567-8\"]".utf8)))
    }

    func testWorkedExamples() {
        for (value, want) in worked {
            expect(value, want)
            XCTAssertEqual(AlImaratRaqmAlHuwiyah.isValid(value), want == nil, "isValid(\(value.debugDescription)) disagrees with validate")
            XCTAssertEqual(AlImaratRaqmAlHuwiyah(value) == nil, want != nil)
            do {
                let id = try AlImaratRaqmAlHuwiyah.parse(value)
                XCTAssertNil(want, "parse(\(value.debugDescription)) accepted")
                sameBytes(id.value, AlImaratRaqmAlHuwiyah.compact(value))
            } catch {
                XCTAssertEqual(error as? ErrorKind, want, "parse(\(value.debugDescription)) threw \(error)")
            }
        }
    }

    func testCompactIsIdempotent() {
        for (value, want) in worked {
            let once = AlImaratRaqmAlHuwiyah.compact(value)
            sameBytes(AlImaratRaqmAlHuwiyah.compact(once), once)
            expect(once, want)
        }
    }

    func testValidationIsTotal() {
        let scalars = Array("784-1980-1234567-8".unicodeScalars)
        let replacements: [Unicode.Scalar] = ["é", "€", "𝟘", "\u{0}", "a", "Z", "-", " ", "\u{301}"]
        for i in scalars.indices {
            for r in replacements {
                var copied = scalars
                copied[i] = r
                let value = String(String.UnicodeScalarView(copied))
                _ = AlImaratRaqmAlHuwiyah.validate(value)
                _ = AlImaratRaqmAlHuwiyah.compact(value)
                _ = AlImaratRaqmAlHuwiyah(value)
            }
        }
        for i in 0..<max(scalars.count - 1, 0) {
            for r in ["é", "ß", "Ñ", "𝟘", "e\u{301}", "🇬🇧"] {
                let value = String(String.UnicodeScalarView(scalars[..<i])) + r + String(String.UnicodeScalarView(scalars[(i + 2)...]))
                _ = AlImaratRaqmAlHuwiyah.validate(value)
            }
        }
        for n in 0..<40 {
            for c in ["0", "9", "A", "é", "€", "§"] {
                _ = AlImaratRaqmAlHuwiyah.validate(String(repeating: c, count: n))
            }
        }
        // Swift strings are always valid Unicode; decoding invalid UTF-8 gives U+FFFD.
        _ = AlImaratRaqmAlHuwiyah.validate(String(decoding: [0xFF, 0xFE], as: UTF8.self))
    }

    func testErrorsNameTheRuleAndNeverEchoTheInput() {
        let error = AlImaratRaqmAlHuwiyah.validate("§84-1980-1234567-8")
        XCTAssertEqual(error, .characters)
        XCTAssertEqual(error?.description, "characters that cannot appear in this identifier")
        XCTAssertFalse(String(describing: error).contains("§"))
        XCTAssertEqual(ErrorKind.checksum.description, "the check digit or check letter does not match")
        XCTAssertEqual(ErrorKind.allCases.map(\.rawValue), ["Characters", "Length", "Checksum", "Date", "Structure"])
    }

    // Scheme-specific cases, ported from the Rust crate's tests.

    func testCoversWorkedCases() {
        expect("084198012345678", .structure)
        expect("784098012345678", .checksum)
    }
}

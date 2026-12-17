<?php

declare(strict_types=1);

namespace PublicProjects\AlImaratRaqmAlHuwiyah\Tests;

use PHPUnit\Framework\Attributes\DataProvider;
use PHPUnit\Framework\TestCase;
use PublicProjects\AlImaratRaqmAlHuwiyah\ErrorKind;
use PublicProjects\AlImaratRaqmAlHuwiyah\IdentifierException;
use PublicProjects\AlImaratRaqmAlHuwiyah\AlImaratRaqmAlHuwiyah;

final class AlImaratRaqmAlHuwiyahTest extends TestCase
{
    /**
     * Every worked example in spec/index.md, with its documented result (null when valid).
     *
     * @return list<array{string, ?ErrorKind}>
     */
    public static function worked(): array
    {
        return [
            ['784-1980-1234567-8', null],
            ['78419851234567', ErrorKind::Length],
            ['78419851234567x', ErrorKind::Characters],
            ['084198012345678', ErrorKind::Structure],
            ['784098012345678', ErrorKind::Checksum],
            ['§84-1980-1234567-8', ErrorKind::Characters],
        ];
    }

    /**
     * Asserts the result of validate for one value; a null expected kind means valid.
     */
    private function expect(string $value, ?ErrorKind $expected): void
    {
        self::assertSame($expected, AlImaratRaqmAlHuwiyah::validate($value), $value);
    }

    public function testExampleIsValidAndEveryConstructorAgrees(): void
    {
        $this->expect('784-1980-1234567-8', null);
        self::assertTrue(AlImaratRaqmAlHuwiyah::isValid('784-1980-1234567-8'));
        $id = AlImaratRaqmAlHuwiyah::parse('784-1980-1234567-8');
        self::assertSame(AlImaratRaqmAlHuwiyah::compact('784-1980-1234567-8'), $id->value());
        self::assertSame('784198012345678', $id->value());
        self::assertSame($id->value(), (string) $id);
        $again = AlImaratRaqmAlHuwiyah::tryParse('784-1980-1234567-8');
        self::assertNotNull($again);
        self::assertTrue($id->equals($again));
        self::assertTrue($id->equals(AlImaratRaqmAlHuwiyah::parse(AlImaratRaqmAlHuwiyah::compact('784-1980-1234567-8'))));
        self::assertFalse($id->equals($id->value()));
        self::assertSame('"784198012345678"', json_encode($id, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES));
    }

    #[DataProvider('worked')]
    public function testWorkedExamples(string $value, ?ErrorKind $expected): void
    {
        $this->expect($value, $expected);
        self::assertSame($expected === null, AlImaratRaqmAlHuwiyah::isValid($value));
        if ($expected === null) {
            self::assertSame(AlImaratRaqmAlHuwiyah::compact($value), AlImaratRaqmAlHuwiyah::parse($value)->value());
        } else {
            try {
                AlImaratRaqmAlHuwiyah::parse($value);
                self::fail('parse accepted an invalid value');
            } catch (IdentifierException $e) {
                self::assertSame($expected, $e->kind());
            }
            self::assertNull(AlImaratRaqmAlHuwiyah::tryParse($value));
        }
    }

    #[DataProvider('worked')]
    public function testCompactIsIdempotent(string $value, ?ErrorKind $expected): void
    {
        $once = AlImaratRaqmAlHuwiyah::compact($value);
        self::assertSame($once, AlImaratRaqmAlHuwiyah::compact($once));
        $this->expect($once, $expected);
    }

    public function testValidationIsTotal(): void
    {
        $chars = preg_split('//u', '784-1980-1234567-8', -1, PREG_SPLIT_NO_EMPTY);
        self::assertIsArray($chars);
        $n = count($chars);
        $values = [];
        for ($i = 0; $i < $n; $i++) {
            foreach (['é', '€', '𝟘', "\0", 'a', 'Z', '-', ' '] as $replacement) {
                $copy = $chars;
                $copy[$i] = $replacement;
                $values[] = implode('', $copy);
            }
        }
        for ($i = 0; $i + 1 < $n; $i++) {
            foreach (['é', 'ß', 'Ñ', '𝟘'] as $replacement) {
                $values[] = implode('', array_slice($chars, 0, $i)) . $replacement . implode('', array_slice($chars, $i + 2));
            }
        }
        for ($k = 0; $k < 40; $k++) {
            foreach (['0', '9', 'A', 'é', '€', '§'] as $c) {
                $values[] = str_repeat($c, $k);
            }
        }
        // Invalid UTF-8 is a PHP string too.
        $values[] = "\xff\xfe";
        foreach ($values as $value) {
            $result = AlImaratRaqmAlHuwiyah::validate($value);
            self::assertSame($result === null, AlImaratRaqmAlHuwiyah::isValid($value));
            $once = AlImaratRaqmAlHuwiyah::compact($value);
            self::assertSame($once, AlImaratRaqmAlHuwiyah::compact($once));
            self::assertSame($result, AlImaratRaqmAlHuwiyah::validate($once));
        }
    }

    public function testErrorsNameTheRuleAndNeverEchoTheInput(): void
    {
        $this->expect('§84-1980-1234567-8', ErrorKind::Characters);
        try {
            AlImaratRaqmAlHuwiyah::parse('§84-1980-1234567-8');
            self::fail('parse accepted an invalid value');
        } catch (IdentifierException $e) {
            self::assertSame(ErrorKind::Characters, $e->kind());
            self::assertSame(ErrorKind::Characters->description(), $e->getMessage());
            self::assertStringNotContainsString('§', $e->getMessage());
        }
        self::assertSame('the check digit or check letter does not match', ErrorKind::Checksum->description());
        self::assertSame(
            [ErrorKind::Characters, ErrorKind::Length, ErrorKind::Checksum, ErrorKind::Date, ErrorKind::Structure],
            ErrorKind::cases(),
        );
        foreach (ErrorKind::cases() as $kind) {
            self::assertSame($kind->name, $kind->value);
        }
    }

    // Scheme-specific cases, ported from the Rust crate's tests.

    public function testCoversWorkedCases(): void
    {
        $this->expect('084198012345678', ErrorKind::Structure);
        $this->expect('784098012345678', ErrorKind::Checksum);
    }
}

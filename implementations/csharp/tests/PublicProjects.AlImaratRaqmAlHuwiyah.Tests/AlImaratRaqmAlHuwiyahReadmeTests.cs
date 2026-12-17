// The README's code examples, run as tests so that the README cannot drift from the code.
// Generated from the same snippets as the README.
using System.Linq;
using Xunit;

namespace PublicProjects.Tests;

public class AlImaratRaqmAlHuwiyahReadmeTests
{
    /// <summary>README: 1. Validate what the user typed</summary>
    [Fact]
    public void Tutorial1()
    {
        var typed = "784-1980-1234567-8";
        if (AlImaratRaqmAlHuwiyah.Validate(typed) is null)
        {
            // Accept the value.
        }
        Assert.True(AlImaratRaqmAlHuwiyah.IsValid(typed));
    }

    /// <summary>README: 2. Tell the user what is wrong</summary>
    [Fact]
    public void Tutorial2()
    {
        static string Message(AlImaratRaqmAlHuwiyahError error) => error switch
        {
                AlImaratRaqmAlHuwiyahError.Characters => "This number contains characters that are not allowed.",
                AlImaratRaqmAlHuwiyahError.Length => "This number has the wrong number of characters.",
                AlImaratRaqmAlHuwiyahError.Checksum => "This number looks mistyped: its check digit does not match.",
                AlImaratRaqmAlHuwiyahError.Date => "The date of birth in this number is not a real date.",
                AlImaratRaqmAlHuwiyahError.Structure => "This number does not follow the issuing rules.",
            _ => "This number is not valid.",
        };

        var error = AlImaratRaqmAlHuwiyah.Validate("\u00a784-1980-1234567-8");
        Assert.Equal("This number contains characters that are not allowed.", error is { } e ? Message(e) : "");
    }

    /// <summary>README: 3. Keep the validated value</summary>
    [Fact]
    public void Tutorial3()
    {
        static string Record(AlImaratRaqmAlHuwiyah id) => $"stored {id.Value.Length} characters";

        var id = AlImaratRaqmAlHuwiyah.Parse("784-1980-1234567-8");
        Assert.Equal("784198012345678", id.Value);
        Assert.Equal("stored 15 characters", Record(id));
    }

    /// <summary>README: 4. Normalize before storing</summary>
    [Fact]
    public void Tutorial4()
    {
        Assert.Equal("784198012345678", AlImaratRaqmAlHuwiyah.Compact("784-1980-1234567-8"));
    }

    /// <summary>README: 5. Check many values at once</summary>
    [Fact]
    public void Tutorial5()
    {
        string[] inputs = ["784-1980-1234567-8", "\u00a784-1980-1234567-8", ""];
        var accepted = inputs.Where(AlImaratRaqmAlHuwiyah.IsValid).ToArray();
        Assert.Equal(new[] { "784-1980-1234567-8" }, accepted);

        var problems = inputs.Select(AlImaratRaqmAlHuwiyah.Validate).Where(error => error is not null).ToArray();
        Assert.Equal(2, problems.Length);
    }

    /// <summary>README: 6. Catch an invalid value</summary>
    [Fact]
    public void Tutorial6()
    {
        var thrown = Assert.Throws<AlImaratRaqmAlHuwiyahException>(() => AlImaratRaqmAlHuwiyah.Parse("\u00a784-1980-1234567-8"));
        Assert.Equal(AlImaratRaqmAlHuwiyahError.Characters, thrown.Error);
        Assert.False(AlImaratRaqmAlHuwiyah.TryParse("\u00a784-1980-1234567-8", out _));
    }
}

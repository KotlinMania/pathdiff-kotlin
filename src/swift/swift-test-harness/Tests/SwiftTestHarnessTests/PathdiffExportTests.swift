import Testing
import Pathdiff

@Suite("Pathdiff Swift Export Suite")
struct PathdiffExportTests {
    @Test("diffPaths computes relative paths across doc examples")
    func diffPathsWorks() {
        #expect(diffPaths(path: "/foo/bar", base: "/foo/bar/baz") == "..")
        #expect(diffPaths(path: "/foo/bar/baz", base: "/foo/bar") == "baz")
        #expect(diffPaths(path: "/foo/bar/quux", base: "/foo/bar/baz") == "../quux")
        #expect(diffPaths(path: "/foo/bar/baz", base: "/foo/bar/quux") == "../baz")
        #expect(diffPaths(path: "/foo/bar", base: "/foo/bar/quux") == "..")
        #expect(diffPaths(path: "/foo/bar", base: "/baz") == "../foo/bar")
        #expect(diffPaths(path: "foo", base: "bar") == "../foo")
    }

    @Test("diffUtf8Paths computes relative paths across doc examples")
    func diffUtf8PathsWorks() {
        #expect(diffUtf8Paths(path: "/foo/bar", base: "/foo/bar/baz") == "..")
        #expect(diffUtf8Paths(path: "/foo/bar/baz", base: "/foo/bar") == "baz")
        #expect(diffUtf8Paths(path: "/foo/bar/quux", base: "/foo/bar/baz") == "../quux")
        #expect(diffUtf8Paths(path: "/foo/bar/baz", base: "/foo/bar/quux") == "../baz")
        #expect(diffUtf8Paths(path: "/foo/bar", base: "/foo/bar/quux") == "..")
        #expect(diffUtf8Paths(path: "/foo/bar", base: "/baz") == "../foo/bar")
        #expect(diffUtf8Paths(path: "foo", base: "bar") == "../foo")
    }

    @Test("diffPaths and diffUtf8Paths handle identity, empty, and current-directory paths")
    func identityEmptyAndCurrentDirectory() {
        #expect(diffPaths(path: ".", base: ".") == "")
        #expect(diffPaths(path: "../foo", base: "../foo") == "")
        #expect(diffPaths(path: "/foo", base: "/foo") == "")
        #expect(diffPaths(path: "", base: "") == "")
        #expect(diffPaths(path: "foo", base: "") == "foo")
        #expect(diffPaths(path: "", base: "foo") == "..")
        #expect(diffPaths(path: ".", base: "foo") == "../.")
        #expect(diffPaths(path: "foo", base: ".") == "foo")
        #expect(diffUtf8Paths(path: "/foo", base: "/.") == "foo")
    }

    @Test("diffPaths and diffUtf8Paths handle Windows drive prefixes and trailing slashes")
    func windowsDriveAndTrailingSlashes() {
        #expect(diffPaths(path: "C:\\foo", base: "C:\\bar") == "../foo")
        #expect(diffPaths(path: "C:\\foo", base: "bar") == "C:\\foo")
        #expect(diffPaths(path: "foo", base: "C:\\bar") == nil)
        #expect(diffPaths(path: "foo/bar/baz/", base: "foo/bar/") == "baz")
        #expect(diffUtf8Paths(path: "foo/bar/baz", base: "foo/bar/baz/") == "")
    }

    @Test("diffPaths and diffUtf8Paths return nil for incompatible bases")
    func incompatibleBasesReturnNil() {
        #expect(diffPaths(path: "foo", base: "/bar") == nil)
        #expect(diffUtf8Paths(path: "foo", base: "/bar") == nil)
        #expect(diffPaths(path: "foo", base: "../bar") == nil)
        #expect(diffUtf8Paths(path: "foo", base: "../bar") == nil)
        #expect(diffPaths(path: "/foo", base: "bar") == "/foo")
        #expect(diffUtf8Paths(path: "/foo", base: "bar") == "/foo")
    }
}

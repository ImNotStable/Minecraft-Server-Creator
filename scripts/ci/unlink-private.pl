#!/usr/bin/env perl
# Copies Markdown from stdin to stdout with every link into a private path (ADR 0156) cut down to its text, so the
# GitHub copy has no dead links. Usage: unlink-private.pl <.private-paths file> <repository path of the document>
# shortcut: only inline [text](path) links are cut; reference-style links, titled links and HTML <a href> into a
# private path stay as dead links on GitHub. Extend the patterns if one shows up there.
use strict;
use warnings;

my ($list, $doc) = @ARGV;
open my $fh, '<', $list or die "$list: $!\n";
my @private = grep { length && !/^#/ } map { s/\s+$//r } <$fh>;
close $fh;
(my $dir = $doc) =~ s{[^/]*$}{};

sub private {
    my $target = shift =~ s/[#?].*//sr;
    return 0 if $target eq '';
    if ($target =~ s{^https://github\.com/ImNotStable/Minecraft-Server-Creator/(?:blob|tree)/[^/]+/}{}) {
    } elsif ($target =~ m{^[a-z][a-z0-9+.-]*:}i) {
        return 0;
    } elsif ($target !~ s{^/}{}) {
        $target = $dir . $target;
    }
    my @parts;
    for (split m{/}, $target) {
        next if $_ eq '' || $_ eq '.';
        if ($_ eq '..') { pop @parts } else { push @parts, $_ }
    }
    my $path = join '/', @parts;
    for my $p (@private) {
        return 1 if $p =~ m{/$} ? index("$path/", $p) == 0 : $path eq $p;
    }
    return 0;
}

local $/;
my $md = <STDIN> // '';
$md =~ s{\[([^\]]*)\]\(([^)\s]+)\)}{private($2) ? $1 : "[$1]($2)"}ge;
print $md;

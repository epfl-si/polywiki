DELETE FROM comment WHERE wikiId NOT IN (SELECT id FROM wiki);

DELETE FROM maskedWiki WHERE wikiId NOT IN (SELECT id FROM wiki);

# note : objectRole table is cleaned automatically

DELETE FROM page WHERE wikiId NOT IN (SELECT id FROM wiki);

DELETE FROM pageArchive WHERE wikiId NOT IN (SELECT id FROM wiki);

DELETE FROM subscription WHERE wikiId NOT IN (SELECT id FROM wiki);

OPTIMIZE TABLE comment;
OPTIMIZE TABLE deletedPage;
OPTIMIZE TABLE maskedWiki;
OPTIMIZE TABLE objectRole;
OPTIMIZE TABLE page;
OPTIMIZE TABLE pageArchive;
OPTIMIZE TABLE roleEntry;
OPTIMIZE TABLE subscription;
OPTIMIZE TABLE wiki;


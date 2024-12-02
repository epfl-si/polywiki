-- count all lines in pageArchive
-- 374677
select count(*) from pageArchive;

-- count page versions older than 2021
select count(*) from pageArchive where created < '2021.01.01';
-- 360293

-- count versions of each archived page
select pageid,count(*) as c from pageArchive group by pageid order by c desc;

-- the single page with the largest number of versions;
select * from pageArchive where pageid=1005;

-- ids of the wiki that are still referenced in pageArchive but no longer exist
select distinct(wikiid) from pageArchive left join wiki on wiki.id=pageArchive.wikiid where wiki.label is null;

-- ids of archived pages belonging to non existing wikis
select distinct(id) from pageArchive join (select distinct(wikiid), label from pageArchive left join wiki on wiki.id=pageArchive.wikiid where label is null) a on pageArchive.wikiid = a.wikiid;

-- idelete all archived pages belonging to non existing wikis
delete from pageArchive where id = ANY (select distinct(id) from pageArchive join (select distinct(wikiid), label from pageArchive left join wiki on wiki.id=pageArchive.wikiid where label is null) a on pageArchive.wikiid = a.wikiid);



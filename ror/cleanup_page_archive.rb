# make tunnel && docker-compose run -T --rm ror ruby cleanup_page_archive.rb
require 'active_support'
require "date"
require "./00models.rb"

# KEEP=100

# # list of pages with more than KEEP edits
# sql="select pageId from (select pageId, count(*) as c from pageArchive group by pageId) as a where a.c>#{KEEP}"
# fatpages=ARWiki.connection.execute(sql).map{|r| r.first}

# puts "There are #{fatpages.count} pages with more than #{KEEP} edits"
# STDOUT.flush

# deletable=[]
# done=1
# total=fatpages.count
# fatpages.each do |id|
# 	puts "fetching page #{id} (#{done}/#{total})"
# 	done += 1
# 	STDOUT.flush if done%10 == 0
# 	deletable += PageArchive.where(pageId: id).order('created DESC').offset(3).map{|e| e.id}
# end
# p deletable
# puts "We can delete #{deletable.count} archived pages"

ONLY_BEFORE="2023-01-01"
KEEP_ANYWAY=3

Wiki.all.each do |w|
	puts "wiki: #{w.id} / #{w.label}"
	sql="""
		SELECT t1.id, t1.pageId, t1.version
		FROM pageArchive t1
		WHERE t1.wikiId = #{w.id} and t1.created < '#{ONLY_BEFORE}' and t1.version < (
		  SELECT max(t2.version) 
		      FROM pageArchive t2
		      WHERE t2.pageId = t1.pageId
		  )-#{KEEP_ANYWAY} order by pageId,version;
	"""
	# deletables=ARWiki.connection.execute(sql).entries.map{|v| [:id, :pageId, :version].zip(v).to_h}
	# deletables.each {|v| puts "#{v[:pageId]}\t\t#{v[:version]}\t\t#{v[:id]}"}

	deletables=ARWiki.connection.execute(sql).entries.map{|v| v[0]}
	puts "Wiki #{w.id} deletables: #{deletables.join(", ")}"
	PageArchive.where(id: deletables).delete_all
end

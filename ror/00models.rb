require 'active_record'
require "erb"

class ARWiki < ActiveRecord::Base
  self.abstract_class = true
  establish_connection(
    adapter:  'mysql2',
    host:     ENV.fetch('DB_SERVER', 'db'),
    port:     ENV.fetch('DB_PORT', '3306'),
    username: ENV.fetch('DB_USERNAME', 'polywiki'),
    password: ENV.fetch('DB_PASSWORD', 'polywiki'),
    database: ENV.fetch('DB_NAME', 'polywiki'),
  )
end

class Page < ARWiki
  self.table_name = 'page'
  belongs_to :wiki, :class_name => "Wiki", :foreign_key => "wikiId"
  belongs_to :user, :class_name => "User", :foreign_key => "userId"
  has_many :comments, :class_name => "comment", :foreign_key => "pageId"
  has_many :edits, :class_name => "PageArchive", :foreign_key => "pageId"
  def formatted_date
    self.created.strftime("%a, %e %b %Y %H:%M:%S +0001")
  end
  def author_sciper
    role.userId
  end
end

class PageArchive < ARWiki
  self.table_name = 'pageArchive'
  belongs_to :wiki, :class_name => "Wiki", :foreign_key => "wikiId"
  belongs_to :page, :class_name => "Page", :foreign_key => "pageId"
end

class Wiki < ARWiki
  self.table_name = 'wiki'
  has_many :pages, :class_name => "Page", :foreign_key => "wikiId"
  has_many :edits, :class_name => "PageArchive", :foreign_key => "wikiId"

  scope :orphan, -> { where(is_orphan: true) }
  scope :adopted, -> { where(is_orphan: false) }
  scope :live, -> { where(is_orphan: false, is_unused: false) }
  scope :used, -> { where(is_unused: false) }
  scope :pub, -> { where(isPublic: 1) }

  # # this is to avoir error due to presence of a 'type' column
  # self.inheritance_column = :_type_disabled
  def roles
    Role.where(businessObjectClassName: 'ch.epfl.kis.polywiki.model.Wiki', business_object_id: self.id)
  end

  def orphan!
    unless is_orphan?
      self.is_orphan = true;
      save
    end
  end

  def set_state(s)
  if s == 'orphan'
    orphan!
  else
    self.is_orphan = false
    self.state = s
    save
  end
end

  def live?
    (not self.is_orphan) and (not self.is_unused)
  end

  def lifespan
    if self.last_page
      (self.last_page.created.to_date -  self.created.to_date).to_i
    else
      0
    end
  end

  def last_page
    self.pages.order('created DESC').first
  end

  def last_page_date
    lup = self.last_page
    lup ? lup.created.to_date : self.created.to_date
  end

  # SELECT count(page.id), page.wiki_id, page.userId, objectRole.principalName, objectRole.role, objectRole.kind, objectRole.business_object_id FROM page, objectRole WHERE page.wiki_id = 4098 AND objectRole.business_object_id = 4098 AND page.userID = objectRole.principalName AND objectRole.kind = 'person' AND objectRole.role = 'editor' group by objectRole.principalName ORDER BY count(page.id) DESC limit 1;  
  def most_active_editor
    sciper = self.pages.joins(
        "INNER JOIN objectRole ON page.userID = objectRole.principalName"
      ).where("objectRole.kind = 'person' AND objectRole.role = 'editor'")
       .group("objectRole.principalName").count("wiki.page.id")
       .to_a.max{|a,b| a[1]<=>b[1]}[0]
    return User.find_by_sciper(sciper)
  end

  def living_writers_ranking
    self.pages.group(:userId).count('wiki.page.id').to_a.sort{|a,b| a[1]<=>b[1]}.map{|a| u=User.find_by_sciper(a[0]); u ? [u, a[1]] : nil}.compact
  end

  def living_writers
    # self.pages.select(:userId).distinct.map{|p| User.find_by_sciper(p.userId)}.compact
    self.pages.includes(:user).map{|p| p.user}.uniq.compact
  end

  def best_admin_roles
    case self.state
      when 'managed'
        self.roles.where(kind: 'person', role: 'administrator')
      when 'unit_managed'
        self.roles.where(kind: 'unit', role: 'administrator')
      when 'promotable'
        self.roles.where(kind: 'person', role: 'editor')
      when 'unit_promotable'
        self.roles.where(kind: 'unit', role: 'editor')
      when 'group_managed'
        self.roles.where(kind: 'group', role: 'administrator')
      when 'abandoned'
        self.roles.where(kind: 'group', role: 'editor')
      when 'orphan'
        nil
    end
  end

  def best_admin_users
    roles = self.best_admin_roles
    roles ? roles.map{|r| r.user} : nil
  end

end

class Comment < ARWiki
  self.table_name = 'comment'
  belongs_to :page, :class_name => "Page", :foreign_key => "page_id"
  belongs_to :user, :class_name => "User", :foreign_key => "user_id"
end

# Role.article.group(:principalName).distinct.count
class Role < ARWiki
  self.table_name = 'objectRole'
  scope :wiki,    -> { where(businessObjectClassName: 'ch.epfl.kis.polywiki.model.Wiki') }
  def sciper
    self.principalName
  end
  def user
    User.where(sciper: self.sciper).first
  end
  def orphan!
    unless is_orphan? && self.state == 'orphan'
      self.is_orphan = true
      self.state = 'orphan'
      save
    end
  end
end

class Subscription < ARWiki
  self.table_name = 'subscription'
  belongs_to :wiki, :class_name => "Wiki", :foreign_key => "wiki_id"
  belongs_to :page, :class_name => "Page", :foreign_key => "page_id"
end

class User < ARWiki
  validates_uniqueness_of :sciper, :on => :create, :message => "sciper must be unique", case_sensitive: true
  def roles
    Role.where(principalName: self.sciper)
  end
  def is_service
    self.kind != "person"
  end
  def url
    case self.kind
    when "person"
      "https://people.epfl.ch/#{self.sciper}"
    when "group"
      "https://groups.epfl.ch/cgi-bin/groups/viewgroup?groupid=#{self.sciper}"
    when "unit"
      "https://search.epfl.ch/?filter=unit&q=#{self.name}"
    else
      ""
    end
  end

  def html_url
    "<a href='#{self.url}'>#{self.name}</a>"
  end

  def url_for_ss
    "#{self.name} (#{self.url})"
  end
end

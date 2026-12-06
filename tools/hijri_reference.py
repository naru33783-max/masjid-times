import math, datetime
def g2j(y,m,d): return datetime.date(y,m,d).toordinal()+1721425  # JDN at noon of that date
def h2j(y,m,d): return d+math.ceil(29.5*(m-1))+(y-1)*354+(3+11*y)//30+1948439
def j2h(j):
    y=(30*(j-1948440)+10646)//10631
    m=min(12,math.ceil((j-29-h2j(y,1,1))/29.5)+1)
    return y,m,j-h2j(y,m,1)+1
for d in [(2026,6,16),(2026,6,17),(2026,12,6),(2027,2,8),(2026,3,20)]:
    print(d, j2h(g2j(*d)))
# round trip over 60 years
bad=0
for i in range(0,22000):
    j=g2j(2000,1,1)+i; y,m,d=j2h(j)
    if h2j(y,m,d)!=j or not(1<=d<=30) or not(1<=m<=12): bad+=1
print("roundtrip bad:",bad)

import collections as c
l=[a[0]for a in c.Counter(map(int,open('input/day01/test.txt'))).most_common()]
print(l[0]*l[1]*l[2],l[-1]*l[-2]*l[-3])